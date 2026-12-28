package com.soundify.ui.widget.panel;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.soundify.security.NetworkUtils;
import com.soundify.ui.widget.ConfigUi;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;

public final class ConfigBrandHeader {
   private final int textureSize;
   private static int QCQGQ61eSj;
   private final String title;
   private transient int hudP3HPo1O;
   private final int textColor;
   private final class_2960 logo;
   private final int gap;
   private final String version;
   private final int logoSize;
   private static String zgvisqldmd;
   private final int padding;
   protected static long Ꮸ;

   public void draw(class_332 var1, class_327 var2, int var3, int var4, int var5, int var6, int var7) {
      int var15 = -739121816 >>> "\u0000\u0000".length() ^ 12557 ^ 1658981706 ^ 16144 ^ 722785364 ^ var7;
      var15 = 9356 ^ 1081059168 ^ var15;
      long var10002 = Ꮸ;

      while (true) {
         switch ((int)var10002) {
            case -1717021759:
               var10002 = 551L ^ -388623174318213323L;
               break;
            case 329431240:
               var10002 = 26609L ^ -6005376894153737554L;
               break;
            case 595324832:
            default:
               String var10001 = this.title;
               long var10004 = Ꮸ;

               while (true) {
                  switch ((int)var10004) {
                     case 86148689:
                        var10004 = 1608L ^ -4366630196523733931L;
                        break;
                     case 595324832:
                     default:
                        int var42 = var5 - this.padding * ("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length());
                        var10004 = Ꮸ;

                        while (true) {
                           switch ((int)var10004) {
                              case -1034378547:
                                 var10004 = (31670L ^ 7104836297271728952L) / (5831910223778829616L >>> "\u0000\u0000".length());
                                 break;
                              case 595324832:
                              default:
                                 int var43 = var42 - this.logoSize;

                                 while (true) {
                                    long var89;
                                    int var67 = (var89 = Ꮸ - (19330L ^ 3888770446923386524L)) == 0L ? 0 : (var89 < 0L ? -1 : 1);
                                    if (Ꮸ != (19330L ^ 3888770446923386524L)) {
                                       if (var67 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          int var44 = var43 - this.gap;

                                          while (true) {
                                             long var90;
                                             int var10003 = (var90 = Ꮸ - (10189L ^ -4927727554332402908L)) == 0L ? 0 : (var90 < 0L ? -1 : 1);
                                             if (Ꮸ != (10189L ^ -4927727554332402908L)) {
                                                if (var10003 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                   String var8 = ConfigUi.fitText(var2, var10001, var44);
                                                   var15 = 24837 ^ 1358076511 ^ var15;
                                                   var15 = 9181 ^ 1383912084 ^ var15;
                                                   long var59 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var59) {
                                                         case 595324832:
                                                         default:
                                                            int var45 = this.logoSize;

                                                            while (true) {
                                                               long var91;
                                                               int var69 = (var91 = Ꮸ - (25801L ^ -8418540059006864812L)) == 0L ? 0 : (var91 < 0L ? -1 : 1);
                                                               if (Ꮸ != (25801L ^ -8418540059006864812L)) {
                                                                  if (var69 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     int var46 = var45 + this.gap;
                                                                     long var10005 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var10005) {
                                                                           case 177929892:
                                                                              var10005 = 1875L ^ 177205322525844395L;
                                                                              break;
                                                                           case 595324832:
                                                                           default:
                                                                              int var9 = var3 + (var5 - (var46 + var2.method_1727(var8))) / (5286 ^ 5284);
                                                                              var15 = 658878904 >>> "\u0000\u0000".length() ^ var15;

                                                                              while (true) {
                                                                                 long var92;
                                                                                 var10003 = (var92 = Ꮸ - (17364L ^ 6614178461456790090L)) == 0L
                                                                                    ? 0
                                                                                    : (var92 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (17364L ^ 6614178461456790090L)) {
                                                                                    if (var10003
                                                                                       == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                       int var10 = var4
                                                                                          + (var6 - (19145 ^ 19147) - this.logoSize) / (18418 ^ 18416);
                                                                                       var15 = 24680 ^ 1041943410 ^ var15;
                                                                                       long var32 = Ꮸ;

                                                                                       while (true) {
                                                                                          switch ((int)var32) {
                                                                                             case 595324832:
                                                                                             default:
                                                                                                RenderPipeline var33 = class_10799.field_56883;
                                                                                                long var62 = Ꮸ;

                                                                                                while (true) {
                                                                                                   switch ((int)var62) {
                                                                                                      case -108308644:
                                                                                                         var62 = (32359L ^ 36436778766388736L)
                                                                                                            / (9137L ^ -539613503076033590L);
                                                                                                         break;
                                                                                                      case 595324832:
                                                                                                      default:
                                                                                                         class_2960 var47 = this.logo;
                                                                                                         long var10008 = Ꮸ;

                                                                                                         while (true) {
                                                                                                            switch ((int)var10008) {
                                                                                                               case -99147645:
                                                                                                                  var10008 = (25427L ^ -7584828354564391050L)
                                                                                                                     / (
                                                                                                                        7442189635728988756L
                                                                                                                           >>> "\u0000\u0000".length()
                                                                                                                     );
                                                                                                                  break;
                                                                                                               case 595324832:
                                                                                                               default:
                                                                                                                  int var10007 = this.logoSize;

                                                                                                                  while (true) {
                                                                                                                     long var93;
                                                                                                                     int var10009 = (
                                                                                                                              var93 = Ꮸ
                                                                                                                                 - (
                                                                                                                                    389L
                                                                                                                                       ^ -2830205035461006226L
                                                                                                                                 )
                                                                                                                           )
                                                                                                                           == 0L
                                                                                                                        ? 0
                                                                                                                        : (var93 < 0L ? -1 : 1);
                                                                                                                     if (Ꮸ != (389L ^ -2830205035461006226L)) {
                                                                                                                        if (var10009
                                                                                                                           == "\u0000\u0000\u0000\u0000"
                                                                                                                                 .length()
                                                                                                                              >>> "\u0000\u0000".length()) {
                                                                                                                           int var79 = this.logoSize;

                                                                                                                           while (true) {
                                                                                                                              long var94;
                                                                                                                              int var10010 = (
                                                                                                                                       var94 = Ꮸ
                                                                                                                                          - (
                                                                                                                                             -7547826986786599900L
                                                                                                                                                >>> "\u0000\u0000"
                                                                                                                                                   .length()
                                                                                                                                          )
                                                                                                                                    )
                                                                                                                                    == 0L
                                                                                                                                 ? 0
                                                                                                                                 : (var94 < 0L ? -1 : 1);
                                                                                                                              if (var10010 != 0) {
                                                                                                                                 if (var10010
                                                                                                                                    == (16888 ^ 16889)) {
                                                                                                                                    var10009 = this.textureSize;
                                                                                                                                    long var10011 = Ꮸ;

                                                                                                                                    while (true) {
                                                                                                                                       switch ((int)var10011) {
                                                                                                                                          case 595324832:
                                                                                                                                          default:
                                                                                                                                             var10010 = this.textureSize;

                                                                                                                                             while (true) {
                                                                                                                                                long var95;
                                                                                                                                                int var10012 = (
                                                                                                                                                         var95 = Ꮸ
                                                                                                                                                            - (
                                                                                                                                                               9064L
                                                                                                                                                                  ^ 793833120657693092L
                                                                                                                                                            )
                                                                                                                                                      )
                                                                                                                                                      == 0L
                                                                                                                                                   ? 0
                                                                                                                                                   : (
                                                                                                                                                      var95
                                                                                                                                                            < 0L
                                                                                                                                                         ? -1
                                                                                                                                                         : 1
                                                                                                                                                   );
                                                                                                                                                if (Ꮸ
                                                                                                                                                   != (
                                                                                                                                                      9064L
                                                                                                                                                         ^ 793833120657693092L
                                                                                                                                                   )) {
                                                                                                                                                   if (var10012
                                                                                                                                                      == "\u0000\u0000\u0000\u0000"
                                                                                                                                                            .length()
                                                                                                                                                         >>> "\u0000\u0000"
                                                                                                                                                            .length()
                                                                                                                                                      )
                                                                                                                                                    {
                                                                                                                                                      while (true) {
                                                                                                                                                         long var96;
                                                                                                                                                         int var10013 = (
                                                                                                                                                                  var96 = Ꮸ
                                                                                                                                                                     - (
                                                                                                                                                                        29213L
                                                                                                                                                                           ^ -3720123085041956185L
                                                                                                                                                                     )
                                                                                                                                                               )
                                                                                                                                                               == 0L
                                                                                                                                                            ? 0
                                                                                                                                                            : (
                                                                                                                                                               var96
                                                                                                                                                                     < 0L
                                                                                                                                                                  ? -1
                                                                                                                                                                  : 1
                                                                                                                                                            );
                                                                                                                                                         if (Ꮸ
                                                                                                                                                            != (
                                                                                                                                                               29213L
                                                                                                                                                                  ^ -3720123085041956185L
                                                                                                                                                            )) {
                                                                                                                                                            if (var10013
                                                                                                                                                               == (
                                                                                                                                                                  13550
                                                                                                                                                                     ^ 13551
                                                                                                                                                               )
                                                                                                                                                               )
                                                                                                                                                             {
                                                                                                                                                               long var87 = Ꮸ;

                                                                                                                                                               while (true) {
                                                                                                                                                                  long var88;
                                                                                                                                                                  switch ((int)var87) {
                                                                                                                                                                     case -1198565724:
                                                                                                                                                                        var88 = 6399744501858137496L
                                                                                                                                                                           >>> "\u0000\u0000"
                                                                                                                                                                              .length();
                                                                                                                                                                        break;
                                                                                                                                                                     case -878568468:
                                                                                                                                                                        var88 = 16422L
                                                                                                                                                                           ^ -1217763575227920617L;
                                                                                                                                                                        break;
                                                                                                                                                                     case 595324832:
                                                                                                                                                                     default:
                                                                                                                                                                        var1.method_25302(
                                                                                                                                                                           var33,
                                                                                                                                                                           var47,
                                                                                                                                                                           var9,
                                                                                                                                                                           var10,
                                                                                                                                                                           0.0F,
                                                                                                                                                                           0.0F,
                                                                                                                                                                           var10007,
                                                                                                                                                                           var79,
                                                                                                                                                                           var10009,
                                                                                                                                                                           var10010,
                                                                                                                                                                           this.textureSize,
                                                                                                                                                                           this.textureSize
                                                                                                                                                                        );
                                                                                                                                                                        var15 = -1096671104
                                                                                                                                                                              >>> "\u0000\u0000"
                                                                                                                                                                                 .length()
                                                                                                                                                                           ^ var15;

                                                                                                                                                                        while (true) {
                                                                                                                                                                           long var97;
                                                                                                                                                                           int var48 = (
                                                                                                                                                                                    var97 = Ꮸ
                                                                                                                                                                                       - (
                                                                                                                                                                                          14647L
                                                                                                                                                                                             ^ 567401291286478980L
                                                                                                                                                                                       )
                                                                                                                                                                                 )
                                                                                                                                                                                 == 0L
                                                                                                                                                                              ? 0
                                                                                                                                                                              : (
                                                                                                                                                                                 var97
                                                                                                                                                                                       < 0L
                                                                                                                                                                                    ? -1
                                                                                                                                                                                    : 1
                                                                                                                                                                              );
                                                                                                                                                                           if (Ꮸ
                                                                                                                                                                              != (
                                                                                                                                                                                 14647L
                                                                                                                                                                                    ^ 567401291286478980L
                                                                                                                                                                              )
                                                                                                                                                                              )
                                                                                                                                                                            {
                                                                                                                                                                              if (var48
                                                                                                                                                                                 == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                       .length()
                                                                                                                                                                                    >>> "\u0000\u0000"
                                                                                                                                                                                       .length()
                                                                                                                                                                                 )
                                                                                                                                                                               {
                                                                                                                                                                                 int var10000 = var9
                                                                                                                                                                                    + this.logoSize;

                                                                                                                                                                                 while (true) {
                                                                                                                                                                                    long var98;
                                                                                                                                                                                    int var50 = (
                                                                                                                                                                                             var98 = Ꮸ
                                                                                                                                                                                                - (
                                                                                                                                                                                                   -6003985668300619824L
                                                                                                                                                                                                      >>> "\u0000\u0000"
                                                                                                                                                                                                         .length()
                                                                                                                                                                                                )
                                                                                                                                                                                          )
                                                                                                                                                                                          == 0L
                                                                                                                                                                                       ? 0
                                                                                                                                                                                       : (
                                                                                                                                                                                          var98
                                                                                                                                                                                                < 0L
                                                                                                                                                                                             ? -1
                                                                                                                                                                                             : 1
                                                                                                                                                                                       );
                                                                                                                                                                                    if (var50
                                                                                                                                                                                       != 0
                                                                                                                                                                                       )
                                                                                                                                                                                     {
                                                                                                                                                                                       if (var50
                                                                                                                                                                                          == (
                                                                                                                                                                                             31842
                                                                                                                                                                                                ^ 31843
                                                                                                                                                                                          )
                                                                                                                                                                                          )
                                                                                                                                                                                        {
                                                                                                                                                                                          int var11 = var10000
                                                                                                                                                                                             + this.gap;
                                                                                                                                                                                          var15 = -157094136
                                                                                                                                                                                                >>> "\u0000\u0000"
                                                                                                                                                                                                   .length()
                                                                                                                                                                                             ^ var15;

                                                                                                                                                                                          while (true) {
                                                                                                                                                                                             long var99;
                                                                                                                                                                                             int var34 = (
                                                                                                                                                                                                      var99 = Ꮸ
                                                                                                                                                                                                         - (
                                                                                                                                                                                                            15064L
                                                                                                                                                                                                               ^ 4989204461893124998L
                                                                                                                                                                                                         )
                                                                                                                                                                                                   )
                                                                                                                                                                                                   == 0L
                                                                                                                                                                                                ? 0
                                                                                                                                                                                                : (
                                                                                                                                                                                                   var99
                                                                                                                                                                                                         < 0L
                                                                                                                                                                                                      ? -1
                                                                                                                                                                                                      : 1
                                                                                                                                                                                                );
                                                                                                                                                                                             if (Ꮸ
                                                                                                                                                                                                != (
                                                                                                                                                                                                   15064L
                                                                                                                                                                                                      ^ 4989204461893124998L
                                                                                                                                                                                                )
                                                                                                                                                                                                )
                                                                                                                                                                                              {
                                                                                                                                                                                                if (var34
                                                                                                                                                                                                   == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                         .length()
                                                                                                                                                                                                      >>> "\u0000\u0000"
                                                                                                                                                                                                         .length()
                                                                                                                                                                                                   )
                                                                                                                                                                                                 {
                                                                                                                                                                                                   long var36 = Ꮸ;

                                                                                                                                                                                                   while (true) {
                                                                                                                                                                                                      switch ((int)var36) {
                                                                                                                                                                                                         case 595324832:
                                                                                                                                                                                                         default:
                                                                                                                                                                                                            int var13;
                                                                                                                                                                                                            if (this.version
                                                                                                                                                                                                               .isEmpty()
                                                                                                                                                                                                               )
                                                                                                                                                                                                             {
                                                                                                                                                                                                               var15 = 22392
                                                                                                                                                                                                                  ^ 1976080333
                                                                                                                                                                                                                  ^ var15;
                                                                                                                                                                                                               var13 = ""
                                                                                                                                                                                                                     .length()
                                                                                                                                                                                                                  >>> "\u0000\u0000"
                                                                                                                                                                                                                     .length();
                                                                                                                                                                                                               var15 = 24702
                                                                                                                                                                                                                  ^ 1535089744
                                                                                                                                                                                                                  ^ var15;
                                                                                                                                                                                                            } else {
                                                                                                                                                                                                               while (true) {
                                                                                                                                                                                                                  long var100;
                                                                                                                                                                                                                  int var52 = (
                                                                                                                                                                                                                           var100 = Ꮸ
                                                                                                                                                                                                                              - (
                                                                                                                                                                                                                                 11463L
                                                                                                                                                                                                                                    ^ -6526396574133744543L
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                        )
                                                                                                                                                                                                                        == 0L
                                                                                                                                                                                                                     ? 0
                                                                                                                                                                                                                     : (
                                                                                                                                                                                                                        var100
                                                                                                                                                                                                                              < 0L
                                                                                                                                                                                                                           ? -1
                                                                                                                                                                                                                           : 1
                                                                                                                                                                                                                     );
                                                                                                                                                                                                                  if (Ꮸ
                                                                                                                                                                                                                     != (
                                                                                                                                                                                                                        11463L
                                                                                                                                                                                                                           ^ -6526396574133744543L
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                   {
                                                                                                                                                                                                                     if (var52
                                                                                                                                                                                                                        == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                              .length()
                                                                                                                                                                                                                           >>> "\u0000\u0000"
                                                                                                                                                                                                                              .length()
                                                                                                                                                                                                                        )
                                                                                                                                                                                                                      {
                                                                                                                                                                                                                        var15 = nunmpjtnmgykuwuy(
                                                                                                                                                                                                                           var15,
                                                                                                                                                                                                                           30137
                                                                                                                                                                                                                              ^ 1777002685
                                                                                                                                                                                                                        );
                                                                                                                                                                                                                        var13 = 30720
                                                                                                                                                                                                                           ^ 30725;
                                                                                                                                                                                                                        var15 = 17852
                                                                                                                                                                                                                           ^ 1197335587
                                                                                                                                                                                                                           ^ var15;
                                                                                                                                                                                                                        break;
                                                                                                                                                                                                                     }

                                                                                                                                                                                                                     int var53 = 11010
                                                                                                                                                                                                                        ^ -705773018;
                                                                                                                                                                                                                  }
                                                                                                                                                                                                               }
                                                                                                                                                                                                            }

                                                                                                                                                                                                            while (true) {
                                                                                                                                                                                                               long var101;
                                                                                                                                                                                                               int var54 = (
                                                                                                                                                                                                                        var101 = Ꮸ
                                                                                                                                                                                                                           - (
                                                                                                                                                                                                                              26004L
                                                                                                                                                                                                                                 ^ -6028183787603350821L
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                     == 0L
                                                                                                                                                                                                                  ? 0
                                                                                                                                                                                                                  : (
                                                                                                                                                                                                                     var101
                                                                                                                                                                                                                           < 0L
                                                                                                                                                                                                                        ? -1
                                                                                                                                                                                                                        : 1
                                                                                                                                                                                                                  );
                                                                                                                                                                                                               if (Ꮸ
                                                                                                                                                                                                                  != (
                                                                                                                                                                                                                     26004L
                                                                                                                                                                                                                        ^ -6028183787603350821L
                                                                                                                                                                                                                  )
                                                                                                                                                                                                                  )
                                                                                                                                                                                                                {
                                                                                                                                                                                                                  if (var54
                                                                                                                                                                                                                     == (
                                                                                                                                                                                                                        7634
                                                                                                                                                                                                                           ^ 7635
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                   {
                                                                                                                                                                                                                     int var12 = var10
                                                                                                                                                                                                                        + (
                                                                                                                                                                                                                              this.logoSize
                                                                                                                                                                                                                                 - (
                                                                                                                                                                                                                                    27917
                                                                                                                                                                                                                                       ^ 27909
                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                           / (
                                                                                                                                                                                                                              "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                    .length()
                                                                                                                                                                                                                                 >>> "\u0000\u0000"
                                                                                                                                                                                                                                    .length()
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                        - var13;
                                                                                                                                                                                                                     var15 = 10590
                                                                                                                                                                                                                        ^ 1913183875
                                                                                                                                                                                                                        ^ var15;
                                                                                                                                                                                                                     long var10006 = Ꮸ;

                                                                                                                                                                                                                     while (true) {
                                                                                                                                                                                                                        switch ((int)var10006) {
                                                                                                                                                                                                                           case -1405807396:
                                                                                                                                                                                                                              var10006 = 19060L
                                                                                                                                                                                                                                 ^ 4433367951692208653L;
                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                           case -1239791243:
                                                                                                                                                                                                                              var10006 = 14391L
                                                                                                                                                                                                                                 ^ -1455771499758416793L;
                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                           case 595324832:
                                                                                                                                                                                                                           default:
                                                                                                                                                                                                                              var10006 = Ꮸ;

                                                                                                                                                                                                                              while (true) {
                                                                                                                                                                                                                                 switch ((int)var10006) {
                                                                                                                                                                                                                                    case -884972735:
                                                                                                                                                                                                                                       var10006 = 9815L
                                                                                                                                                                                                                                          ^ -8761305787109912434L;
                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                    case 595324832:
                                                                                                                                                                                                                                    default:
                                                                                                                                                                                                                                       var1.method_25303(
                                                                                                                                                                                                                                          var2,
                                                                                                                                                                                                                                          var8,
                                                                                                                                                                                                                                          var11,
                                                                                                                                                                                                                                          var12,
                                                                                                                                                                                                                                          this.textColor
                                                                                                                                                                                                                                       );
                                                                                                                                                                                                                                       var15 = -1391288204
                                                                                                                                                                                                                                             >>> "\u0000\u0000"
                                                                                                                                                                                                                                                .length()
                                                                                                                                                                                                                                          ^ var15;
                                                                                                                                                                                                                                       long var37 = Ꮸ;

                                                                                                                                                                                                                                       while (true) {
                                                                                                                                                                                                                                          long var38;
                                                                                                                                                                                                                                          switch ((int)var37) {
                                                                                                                                                                                                                                             case 41116041:
                                                                                                                                                                                                                                                var38 = 22956L
                                                                                                                                                                                                                                                   ^ 5433726349371695014L;
                                                                                                                                                                                                                                                break;
                                                                                                                                                                                                                                             case 595324832:
                                                                                                                                                                                                                                             default:
                                                                                                                                                                                                                                                String var31 = this.version;

                                                                                                                                                                                                                                                while (true) {
                                                                                                                                                                                                                                                   long var102;
                                                                                                                                                                                                                                                   int var39 = (
                                                                                                                                                                                                                                                            var102 = Ꮸ
                                                                                                                                                                                                                                                               - (
                                                                                                                                                                                                                                                                  21630L
                                                                                                                                                                                                                                                                     ^ 8348820322924637834L
                                                                                                                                                                                                                                                               )
                                                                                                                                                                                                                                                         )
                                                                                                                                                                                                                                                         == 0L
                                                                                                                                                                                                                                                      ? 0
                                                                                                                                                                                                                                                      : (
                                                                                                                                                                                                                                                         var102
                                                                                                                                                                                                                                                               < 0L
                                                                                                                                                                                                                                                            ? -1
                                                                                                                                                                                                                                                            : 1
                                                                                                                                                                                                                                                      );
                                                                                                                                                                                                                                                   if (Ꮸ
                                                                                                                                                                                                                                                      != (
                                                                                                                                                                                                                                                         21630L
                                                                                                                                                                                                                                                            ^ 8348820322924637834L
                                                                                                                                                                                                                                                      )
                                                                                                                                                                                                                                                      )
                                                                                                                                                                                                                                                    {
                                                                                                                                                                                                                                                      if (var39
                                                                                                                                                                                                                                                         == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                               .length()
                                                                                                                                                                                                                                                            >>> "\u0000\u0000"
                                                                                                                                                                                                                                                               .length()
                                                                                                                                                                                                                                                         )
                                                                                                                                                                                                                                                       {
                                                                                                                                                                                                                                                         if (!var31.isEmpty()
                                                                                                                                                                                                                                                            )
                                                                                                                                                                                                                                                          {
                                                                                                                                                                                                                                                            var15 = 30856
                                                                                                                                                                                                                                                               ^ 1922867916
                                                                                                                                                                                                                                                               ^ var15;

                                                                                                                                                                                                                                                            while (true) {
                                                                                                                                                                                                                                                               long var103;
                                                                                                                                                                                                                                                               var10003 = (
                                                                                                                                                                                                                                                                        var103 = Ꮸ
                                                                                                                                                                                                                                                                           - (
                                                                                                                                                                                                                                                                              24058L
                                                                                                                                                                                                                                                                                 ^ -1751152010816541408L
                                                                                                                                                                                                                                                                           )
                                                                                                                                                                                                                                                                     )
                                                                                                                                                                                                                                                                     == 0L
                                                                                                                                                                                                                                                                  ? 0
                                                                                                                                                                                                                                                                  : (
                                                                                                                                                                                                                                                                     var103
                                                                                                                                                                                                                                                                           < 0L
                                                                                                                                                                                                                                                                        ? -1
                                                                                                                                                                                                                                                                        : 1
                                                                                                                                                                                                                                                                  );
                                                                                                                                                                                                                                                               if (Ꮸ
                                                                                                                                                                                                                                                                  != (
                                                                                                                                                                                                                                                                     24058L
                                                                                                                                                                                                                                                                        ^ -1751152010816541408L
                                                                                                                                                                                                                                                                  )
                                                                                                                                                                                                                                                                  )
                                                                                                                                                                                                                                                                {
                                                                                                                                                                                                                                                                  if (var10003
                                                                                                                                                                                                                                                                     == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                                           .length()
                                                                                                                                                                                                                                                                        >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                           .length()
                                                                                                                                                                                                                                                                     )
                                                                                                                                                                                                                                                                   {
                                                                                                                                                                                                                                                                     int var71 = var12
                                                                                                                                                                                                                                                                        + (
                                                                                                                                                                                                                                                                           6268
                                                                                                                                                                                                                                                                              ^ 6263
                                                                                                                                                                                                                                                                        );
                                                                                                                                                                                                                                                                     int var73 = 31463
                                                                                                                                                                                                                                                                        ^ -3101899;
                                                                                                                                                                                                                                                                     var10006 = Ꮸ;

                                                                                                                                                                                                                                                                     while (true) {
                                                                                                                                                                                                                                                                        switch ((int)var10006) {
                                                                                                                                                                                                                                                                           case -1918466501:
                                                                                                                                                                                                                                                                              var10006 = 3494L
                                                                                                                                                                                                                                                                                 ^ 4794447850068767926L;
                                                                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                                                                           case 366220415:
                                                                                                                                                                                                                                                                              var10006 = 3673L
                                                                                                                                                                                                                                                                                 ^ 6333741138028525897L;
                                                                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                                                                           case 507280311:
                                                                                                                                                                                                                                                                              var10006 = 10817L
                                                                                                                                                                                                                                                                                 ^ 8205357376804082464L;
                                                                                                                                                                                                                                                                              break;
                                                                                                                                                                                                                                                                           case 595324832:
                                                                                                                                                                                                                                                                           default:
                                                                                                                                                                                                                                                                              var1.method_25303(
                                                                                                                                                                                                                                                                                 var2,
                                                                                                                                                                                                                                                                                 this.version,
                                                                                                                                                                                                                                                                                 var11,
                                                                                                                                                                                                                                                                                 var71,
                                                                                                                                                                                                                                                                                 var73
                                                                                                                                                                                                                                                                              );
                                                                                                                                                                                                                                                                              var15 = 995
                                                                                                                                                                                                                                                                                 ^ 1198760434
                                                                                                                                                                                                                                                                                 ^ var15;
                                                                                                                                                                                                                                                                              return;
                                                                                                                                                                                                                                                                        }

                                                                                                                                                                                                                                                                        var10006 /= 6593L
                                                                                                                                                                                                                                                                           ^ -2889519127361245602L;
                                                                                                                                                                                                                                                                     }
                                                                                                                                                                                                                                                                  }

                                                                                                                                                                                                                                                                  var10003 = 1325
                                                                                                                                                                                                                                                                     ^ -1554574626;
                                                                                                                                                                                                                                                               }
                                                                                                                                                                                                                                                            }
                                                                                                                                                                                                                                                         } else {
                                                                                                                                                                                                                                                            while (true) {
                                                                                                                                                                                                                                                               long var104;
                                                                                                                                                                                                                                                               int var56 = (
                                                                                                                                                                                                                                                                        var104 = Ꮸ
                                                                                                                                                                                                                                                                           - (
                                                                                                                                                                                                                                                                              19882L
                                                                                                                                                                                                                                                                                 ^ -4627208577174209880L
                                                                                                                                                                                                                                                                           )
                                                                                                                                                                                                                                                                     )
                                                                                                                                                                                                                                                                     == 0L
                                                                                                                                                                                                                                                                  ? 0
                                                                                                                                                                                                                                                                  : (
                                                                                                                                                                                                                                                                     var104
                                                                                                                                                                                                                                                                           < 0L
                                                                                                                                                                                                                                                                        ? -1
                                                                                                                                                                                                                                                                        : 1
                                                                                                                                                                                                                                                                  );
                                                                                                                                                                                                                                                               if (Ꮸ
                                                                                                                                                                                                                                                                  != (
                                                                                                                                                                                                                                                                     19882L
                                                                                                                                                                                                                                                                        ^ -4627208577174209880L
                                                                                                                                                                                                                                                                  )
                                                                                                                                                                                                                                                                  )
                                                                                                                                                                                                                                                                {
                                                                                                                                                                                                                                                                  if (var56
                                                                                                                                                                                                                                                                     == "\u0000\u0000\u0000\u0000"
                                                                                                                                                                                                                                                                           .length()
                                                                                                                                                                                                                                                                        >>> "\u0000\u0000"
                                                                                                                                                                                                                                                                           .length()
                                                                                                                                                                                                                                                                     )
                                                                                                                                                                                                                                                                   {
                                                                                                                                                                                                                                                                     var15 = nunmpjtnmgykuwuy(
                                                                                                                                                                                                                                                                        var15,
                                                                                                                                                                                                                                                                        1115
                                                                                                                                                                                                                                                                           ^ 904887310
                                                                                                                                                                                                                                                                     );
                                                                                                                                                                                                                                                                     return;
                                                                                                                                                                                                                                                                  }

                                                                                                                                                                                                                                                                  int var57 = 6629
                                                                                                                                                                                                                                                                     ^ -1193492207;
                                                                                                                                                                                                                                                               }
                                                                                                                                                                                                                                                            }
                                                                                                                                                                                                                                                         }
                                                                                                                                                                                                                                                      }

                                                                                                                                                                                                                                                      int var40 = 27901
                                                                                                                                                                                                                                                         ^ 2123440198;
                                                                                                                                                                                                                                                   }
                                                                                                                                                                                                                                                }
                                                                                                                                                                                                                                             case 837328797:
                                                                                                                                                                                                                                                var38 = 11702L
                                                                                                                                                                                                                                                   ^ 6978887188658536405L;
                                                                                                                                                                                                                                                break;
                                                                                                                                                                                                                                             case 2089720322:
                                                                                                                                                                                                                                                var38 = 11147L
                                                                                                                                                                                                                                                   ^ -2623870396153313623L;
                                                                                                                                                                                                                                          }

                                                                                                                                                                                                                                          var37 = var38
                                                                                                                                                                                                                                             / (
                                                                                                                                                                                                                                                5268147473843098900L
                                                                                                                                                                                                                                                   >>> "\u0000\u0000"
                                                                                                                                                                                                                                                      .length()
                                                                                                                                                                                                                                             );
                                                                                                                                                                                                                                       }
                                                                                                                                                                                                                                    case 623596322:
                                                                                                                                                                                                                                       var10006 = 27213L
                                                                                                                                                                                                                                          ^ -4866634311711391962L;
                                                                                                                                                                                                                                       break;
                                                                                                                                                                                                                                    case 1704363156:
                                                                                                                                                                                                                                       var10006 = 6443L
                                                                                                                                                                                                                                          ^ -6252549756719124957L;
                                                                                                                                                                                                                                 }

                                                                                                                                                                                                                                 var10006 /= 20156L
                                                                                                                                                                                                                                    ^ 7068060377580911701L;
                                                                                                                                                                                                                              }
                                                                                                                                                                                                                           case 2012864693:
                                                                                                                                                                                                                              var10006 = 29544L
                                                                                                                                                                                                                                 ^ 6592699563062191565L;
                                                                                                                                                                                                                        }

                                                                                                                                                                                                                        var10006 /= 6713L
                                                                                                                                                                                                                           ^ -2918002833700460720L;
                                                                                                                                                                                                                     }
                                                                                                                                                                                                                  }

                                                                                                                                                                                                                  int var55 = 12739
                                                                                                                                                                                                                     ^ -1554499707;
                                                                                                                                                                                                               }
                                                                                                                                                                                                            }
                                                                                                                                                                                                         case 1812848521:
                                                                                                                                                                                                            var36 = (
                                                                                                                                                                                                                  2408L
                                                                                                                                                                                                                     ^ 3082408842559514498L
                                                                                                                                                                                                               )
                                                                                                                                                                                                               / (
                                                                                                                                                                                                                  22049L
                                                                                                                                                                                                                     ^ -3018649549723183335L
                                                                                                                                                                                                               );
                                                                                                                                                                                                      }
                                                                                                                                                                                                   }
                                                                                                                                                                                                }

                                                                                                                                                                                                int var35 = 32701
                                                                                                                                                                                                   ^ 335418484;
                                                                                                                                                                                             }
                                                                                                                                                                                          }
                                                                                                                                                                                       }

                                                                                                                                                                                       int var51 = 26859
                                                                                                                                                                                          ^ -644229512;
                                                                                                                                                                                    }
                                                                                                                                                                                 }
                                                                                                                                                                              }

                                                                                                                                                                              int var49 = 14529
                                                                                                                                                                                 ^ -1274915879;
                                                                                                                                                                           }
                                                                                                                                                                        }
                                                                                                                                                                     case 1358569814:
                                                                                                                                                                        var88 = 7213L
                                                                                                                                                                           ^ -3547689242814107646L;
                                                                                                                                                                  }

                                                                                                                                                                  var87 = var88
                                                                                                                                                                     / (
                                                                                                                                                                        21415L
                                                                                                                                                                           ^ 5203424181594311015L
                                                                                                                                                                     );
                                                                                                                                                               }
                                                                                                                                                            }

                                                                                                                                                            var10013 = 19754
                                                                                                                                                               ^ -1923964265;
                                                                                                                                                         }
                                                                                                                                                      }
                                                                                                                                                   }

                                                                                                                                                   var10012 = 443
                                                                                                                                                      ^ 435740412;
                                                                                                                                                }
                                                                                                                                             }
                                                                                                                                          case 798247097:
                                                                                                                                             var10011 = 24298L
                                                                                                                                                ^ -7786371913714553690L;
                                                                                                                                             break;
                                                                                                                                          case 1114863738:
                                                                                                                                             var10011 = 3792L
                                                                                                                                                ^ -2548485108618283121L;
                                                                                                                                             break;
                                                                                                                                          case 1124213055:
                                                                                                                                             var10011 = 3499467813859230828L
                                                                                                                                                >>> "\u0000\u0000"
                                                                                                                                                   .length();
                                                                                                                                       }

                                                                                                                                       var10011 /= 12930L
                                                                                                                                          ^ 1090521522744580847L;
                                                                                                                                    }
                                                                                                                                 }

                                                                                                                                 var10010 = 11131 ^ -1580011827;
                                                                                                                              }
                                                                                                                           }
                                                                                                                        }

                                                                                                                        var10009 = 11550 ^ 2023991421;
                                                                                                                     }
                                                                                                                  }
                                                                                                            }
                                                                                                         }
                                                                                                   }
                                                                                                }
                                                                                             case 1232500607:
                                                                                                var32 = (23788L ^ -1706980547649106792L)
                                                                                                   / (1070720205437772272L >>> "\u0000\u0000".length());
                                                                                          }
                                                                                       }
                                                                                    }

                                                                                    var10003 = 18540 ^ 1560110549;
                                                                                 }
                                                                              }
                                                                           case 1462383264:
                                                                              var10005 = 27821L ^ 3452051776712848188L;
                                                                        }

                                                                        var10005 /= 13433L ^ 6042808234252115738L;
                                                                     }
                                                                  }

                                                                  int var70 = -271338904 >>> "\u0000\u0000".length();
                                                               }
                                                            }
                                                         case 2117772312:
                                                            var59 = (15090L ^ -8944605271505234434L) / (24557L ^ -4869061042840281700L);
                                                      }
                                                   }
                                                }

                                                var10003 = 306819948 >>> "\u0000\u0000".length();
                                             }
                                          }
                                       }

                                       int var68 = -533272200 >>> "\u0000\u0000".length();
                                    }
                                 }
                           }
                        }
                     case 1791492557:
                        var10004 = 11743L ^ -4262961147569215717L;
                  }

                  var10004 /= 9227L ^ -2439137238185155717L;
               }
            case 610715426:
               var10002 = 24963L ^ -5834624588205558948L;
         }

         var10002 /= 12758L ^ -7986550544085734177L;
      }
   }

   static {
      long var10000 = Ꮸ;

      while (true) {
         switch ((int)var10000) {
            case 595324832:
            default:
               byte[] var4 = uzystqmnrrhfhww();
               long var10001 = Ꮸ;

               while (true) {
                  switch ((int)var10001) {
                     case -519004174:
                        var10001 = 11279L ^ -5006762605991382071L;
                        break;
                     case 595324832:
                     default:
                        while (true) {
                           long var19;
                           int var11 = (var19 = Ꮸ - (1615315550294339216L >>> "\u0000\u0000".length())) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                           if (var11 != 0) {
                              if (var11 == (21136 ^ 21137)) {
                                 CharBuffer var5 = ByteBuffer.wrap(var4).asCharBuffer();
                                 var10001 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10001) {
                                       case -103628638:
                                          var10001 = (1913L ^ -1137904344448819887L) / (2851337108961848468L >>> "\u0000\u0000".length());
                                          break;
                                       case 595324832:
                                       default:
                                          String var6 = var5.toString();
                                          var10001 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10001) {
                                                case -1900211442:
                                                   var10001 = (24975L ^ 8084031909653143916L) / (14178L ^ -5709473210529120843L);
                                                   break;
                                                case 595324832:
                                                default:
                                                   zgvisqldmd = var6;
                                                   var10000 = Ꮸ;

                                                   while (true) {
                                                      switch ((int)var10000) {
                                                         case -1650797333:
                                                            var10000 = 26722L ^ 6247261638427870625L;
                                                            break;
                                                         case 28302544:
                                                            var10000 = 24608L ^ 3902191371751716221L;
                                                            break;
                                                         case 595324832:
                                                         default:
                                                            Random var9 = new Random;
                                                            long var10002 = -4381890627769460616L >>> "\u0000\u0000".length();
                                                            long var10003 = Ꮸ;

                                                            while (true) {
                                                               switch ((int)var10003) {
                                                                  case 595324832:
                                                                  default:
                                                                     var9./* $VF: Unable to resugar constructor */<init>(var10002);
                                                                     var10001 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var10001) {
                                                                           case -656084867:
                                                                              var10001 = 21449L ^ -5216469707879915615L;
                                                                              break;
                                                                           case -372501942:
                                                                              var10001 = 23222L ^ -3431017363230231236L;
                                                                              break;
                                                                           case 595324832:
                                                                           default:
                                                                              int var3 = var9.nextInt();

                                                                              while (true) {
                                                                                 long var20;
                                                                                 int var16 = (var20 = Ꮸ - (10577L ^ 7304368435810861512L)) == 0L
                                                                                    ? 0
                                                                                    : (var20 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (10577L ^ 7304368435810861512L)) {
                                                                                    if (var16
                                                                                       == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                                       QCQGQ61eSj = 522 ^ 1848867556 ^ var3;
                                                                                       return;
                                                                                    }

                                                                                    int var17 = 6945 ^ 1899348391;
                                                                                 }
                                                                              }
                                                                        }

                                                                        var10001 /= 31920L ^ 5003400599684348294L;
                                                                     }
                                                                  case 1006251337:
                                                                     var10003 = (15055L ^ -4833228213479594732L) / (3396L ^ -4986271503239465239L);
                                                               }
                                                            }
                                                         case 1572472229:
                                                            var10000 = 7768L ^ -463177695220987281L;
                                                      }

                                                      var10000 /= 4497L ^ 141400901177449938L;
                                                   }
                                             }
                                          }
                                    }
                                 }
                              }

                              int var12 = 25202 ^ 823004300;
                           }
                        }
                     case 812974723:
                        var10001 = 21452L ^ 3133178959395113972L;
                  }

                  var10001 /= 21812L ^ 8594142092026665784L;
               }
            case 877092765:
               var10000 = (772L ^ 7220652864671280736L) / (17608L ^ -6989000455990944451L);
         }
      }
   }

   public static String mdcannirxz(byte[] var0, int var1) {
      while (true) {
         long var36;
         int var10001 = (var36 = Ꮸ - (1959L ^ -6900459226620882720L)) == 0L ? 0 : (var36 < 0L ? -1 : 1);
         if (Ꮸ != (1959L ^ -6900459226620882720L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               while (true) {
                  long var37;
                  var10001 = (var37 = Ꮸ - (22181L ^ 5823021910890503877L)) == 0L ? 0 : (var37 < 0L ? -1 : 1);
                  if (Ꮸ != (22181L ^ 5823021910890503877L)) {
                     if (var10001 == (9457 ^ 9456)) {
                        byte[] var2 = Integer.toString(var1).getBytes();
                        byte var6 = var0["".length() >>> "\u0000\u0000".length()];
                        byte var9 = var0["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var10 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
                        byte var11 = var0[25009 ^ 25010];
                        byte var7 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()];
                        byte var12 = var0["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        byte var13 = var0[26048 ^ 26054];
                        byte var14 = var0[15736 ^ 15743];
                        int var3 = (var7 & (1691 ^ 1636))
                              << (
                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()
                              )
                           | (var12 & 1020 >>> "\u0000\u0000".length())
                              << (
                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()
                              )
                           | (var13 & (20631 ^ 20584))
                              << (
                                 "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                       .length()
                                    >>> "\u0000\u0000".length()
                              )
                           | var14 & (3542 ^ 3369);
                        long var10000 = Ꮸ;

                        while (true) {
                           switch ((int)var10000) {
                              case -862282963:
                                 var10000 = 4401L ^ -8994664708745369048L;
                                 break;
                              case 391561659:
                                 var10000 = 7267L ^ 7889249885285909190L;
                                 break;
                              case 595324832:
                              default:
                                 Charset var15 = StandardCharsets.UTF_16BE;
                                 var10000 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10000) {
                                       case 595324832:
                                       default:
                                          String var22 = zgvisqldmd;
                                          int var10002 = var3
                                             + (
                                                (var6 & (31239 ^ 31480))
                                                      << (
                                                         "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                                                               .length()
                                                            >>> "\u0000\u0000".length()
                                                      )
                                                   | (var9 & (5905 ^ 6126)) << (16597 ^ 16581)
                                                   | (var10 & 1020 >>> "\u0000\u0000".length()) << (4304 ^ 4312)
                                                   | var11 & 1020 >>> "\u0000\u0000".length()
                                             );
                                          long var10003 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10003) {
                                                case -804581962:
                                                   var10003 = 30970L ^ -1605216768429186614L;
                                                   break;
                                                case 595324832:
                                                default:
                                                   String var23 = var22.substring(var3, var10002);
                                                   long var30 = Ꮸ;

                                                   while (true) {
                                                      long var33;
                                                      switch ((int)var30) {
                                                         case -2013947659:
                                                            var33 = 2566L ^ -2758442697198336300L;
                                                            break;
                                                         case -1386421803:
                                                            var33 = 5436L ^ 6900456569026639626L;
                                                            break;
                                                         case 595324832:
                                                         default:
                                                            byte[] var4 = var23.getBytes(var15);

                                                            for (int var5 = "".length() >>> "\u0000\u0000".length(); var5 < var4.length; var5 += 9751 ^ 9750) {
                                                               byte var16 = var4[var5];
                                                               int var19 = var5 % var2.length;
                                                               byte var18 = var2[var19];
                                                               int var17 = var16 ^ var18;
                                                               var4[var5] = (byte)var17;
                                                            }

                                                            while (true) {
                                                               long var38;
                                                               int var24 = (var38 = Ꮸ - (21713L ^ -7880113286671328252L)) == 0L ? 0 : (var38 < 0L ? -1 : 1);
                                                               if (Ꮸ != (21713L ^ -7880113286671328252L)) {
                                                                  if (var24 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                                                     String var8 = new String;
                                                                     long var31 = Ꮸ;

                                                                     while (true) {
                                                                        long var32;
                                                                        switch ((int)var31) {
                                                                           case 455608345:
                                                                              var32 = 20709L ^ 1533329232596779363L;
                                                                              break;
                                                                           case 595324832:
                                                                           default:
                                                                              var10003 = Ꮸ;

                                                                              while (true) {
                                                                                 switch ((int)var10003) {
                                                                                    case -568217936:
                                                                                       var10003 = (-7198727734940377120L >>> "\u0000\u0000".length())
                                                                                          / (-8681728419913289460L >>> "\u0000\u0000".length());
                                                                                       break;
                                                                                    case 595324832:
                                                                                    default:
                                                                                       var8./* $VF: Unable to resugar constructor */<init>(
                                                                                          var4, StandardCharsets.UTF_16BE
                                                                                       );
                                                                                       return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var8));
                                                                                 }
                                                                              }
                                                                           case 907948729:
                                                                              var32 = 9038L ^ -872282961525411600L;
                                                                        }

                                                                        var31 = var32 / (17894L ^ 703230543072267472L);
                                                                     }
                                                                  }

                                                                  int var25 = 28208 ^ 611392140;
                                                               }
                                                            }
                                                      }

                                                      var30 = var33 / (13095L ^ 4277332487779352631L);
                                                   }
                                                case 1927140658:
                                                   var10003 = 21016L ^ 9095803186765223913L;
                                             }

                                             var10003 /= 32398L ^ -1894857454662903334L;
                                          }
                                       case 725808893:
                                          var10000 = 23405L ^ 7755223846259807778L;
                                          break;
                                       case 988719706:
                                          var10000 = 26490L ^ -3916630554759272730L;
                                          break;
                                       case 2080590472:
                                          var10000 = 5156L ^ 5625099228837309026L;
                                    }

                                    var10000 /= 27043L ^ -1695968962078480145L;
                                 }
                           }

                           var10000 /= 24461L ^ 2131727099176580503L;
                        }
                     }

                     var10001 = 29143 ^ 1262475302;
                  }
               }
            }

            var10001 = 27912 ^ -1439118958;
         }
      }
   }

   public int width(class_327 var1, int var2) {
      int var5 = -1826064876 >>> "\u0000\u0000".length() ^ 1523 ^ 612950952 ^ -1403802352 >>> "\u0000\u0000".length() ^ var2;
      var5 = -1464743248 >>> "\u0000\u0000".length() ^ var5;

      while (true) {
         long var16;
         int var10001 = (var16 = Ꮸ - (3869L ^ -7636133223962143931L)) == 0L ? 0 : (var16 < 0L ? -1 : 1);
         if (Ꮸ != (3869L ^ -7636133223962143931L)) {
            if (var10001 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
               int var10000 = this.padding * (4283 ^ 4281);
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -279914484:
                        var10002 = (28396L ^ -8019614753784844314L) / (9878L ^ -576400348698638160L);
                        break;
                     case 595324832:
                     default:
                        var10000 += this.logoSize;

                        while (true) {
                           long var17;
                           int var10 = (var17 = Ꮸ - (20884L ^ -6488975725406051755L)) == 0L ? 0 : (var17 < 0L ? -1 : 1);
                           if (Ꮸ != (20884L ^ -6488975725406051755L)) {
                              if (var10 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                 var10000 += this.gap;

                                 while (true) {
                                    long var18;
                                    int var10003 = (var18 = Ꮸ - (2633L ^ 1079627926296642757L)) == 0L ? 0 : (var18 < 0L ? -1 : 1);
                                    if (Ꮸ != (2633L ^ 1079627926296642757L)) {
                                       if (var10003 == (23879 ^ 23878)) {
                                          String var12 = this.title;

                                          while (true) {
                                             long var19;
                                             var10003 = (var19 = Ꮸ - (7883665436877390748L >>> "\u0000\u0000".length())) == 0L ? 0 : (var19 < 0L ? -1 : 1);
                                             if (var10003 != 0) {
                                                if (var10003 == (25010 ^ 25011)) {
                                                   return var10000 + var1.method_1727(var12);
                                                }

                                                var10003 = 32598 ^ -2044363422;
                                             }
                                          }
                                       }

                                       var10003 = 16228 ^ 1516323732;
                                    }
                                 }
                              }

                              int var11 = 7626 ^ -119132308;
                           }
                        }
                  }
               }
            }

            var10001 = 13038 ^ -1048812052;
         }
      }
   }

   private static int nunmpjtnmgykuwuy(int var0, int var1) {
      return var1 ^ var0;
   }

   public ConfigBrandHeader(class_2960 var1, int var2, int var3, int var4, int var5, String var6, String var7, int var8, int var9) {
      int var12 = 13189 ^ 1982315953 ^ 8742 ^ 2044969148;
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -827684025:
               var10001 = 19654L ^ -2266432765321812785L;
               break;
            case -665868091:
               var10001 = 23337L ^ -1246450220221849858L;
               break;
            case -432140807:
               var10001 = 9840L ^ -6373232825157488335L;
               break;
            case 595324832:
            default:
               super();
               int var32 = 26591 ^ 619802814;
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -2001461243:
                        var10002 = 26863L ^ 4812390396916538324L;
                        break;
                     case -1767417937:
                        var10002 = 22831L ^ 7461404910463732962L;
                        break;
                     case -833089069:
                        var10002 = 5894L ^ -148196849136314816L;
                        break;
                     case 595324832:
                     default:
                        var12 = nunmpjtnmgykuwuy(var12, var32);
                        int var10000 = 4807 ^ 1811539087;
                        int var33 = 3935 ^ 1870730093;
                        byte[] var14 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(11589 ^ 11627);
                        var14[19304 ^ 19311] = (byte)(17636 ^ 17628);
                        var14[32345 ^ 32346] = (byte)(28416 ^ 28465);
                        var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(192 >>> "\u0000\u0000".length());
                        var14[7518 ^ 7511] = (byte)(21233 ^ 21192);
                        var14[25160 ^ 25161] = (byte)(7327 ^ 7338);
                        var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
                           >>> "\u0000\u0000".length()] = (byte)(19055 ^ 19039);
                        var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(208 >>> "\u0000\u0000".length());
                        var14["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(26344 ^ 26330);
                        var14[19768 ^ 19774] = (byte)(212 >>> "\u0000\u0000".length());
                        var14["".length() >>> "\u0000\u0000".length()] = (byte)(196 >>> "\u0000\u0000".length());
                        String var39 = new String(var14);
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -673277042:
                                 var10003 = 6140L ^ -94354983850370017L;
                                 break;
                              case 595324832:
                              default:
                                 var12 = var10000 ^ var33 ^ Integer.parseInt(var39) ^ var9;

                                 while (true) {
                                    long var67;
                                    int var40 = (var67 = Ꮸ - (26146L ^ -3376847225083000240L)) == 0L ? 0 : (var67 < 0L ? -1 : 1);
                                    if (Ꮸ != (26146L ^ -3376847225083000240L)) {
                                       if (var40 == "\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()) {
                                          int var34 = 24719 ^ 1285177743 ^ QCQGQ61eSj;
                                          var10002 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10002) {
                                                case -1798618785:
                                                   var10002 = 23586L ^ 7738802545136782886L;
                                                   break;
                                                case -252970380:
                                                   var10002 = 30166L ^ -1617114833010681394L;
                                                   break;
                                                case -106796584:
                                                   var10002 = 10287L ^ -727520091365002057L;
                                                   break;
                                                case 595324832:
                                                default:
                                                   this.hudP3HPo1O = var34;

                                                   label254:
                                                   while (true) {
                                                      var10001 = Ꮸ;

                                                      while (true) {
                                                         switch ((int)var10001) {
                                                            case -919976334:
                                                               var10001 = 467L ^ 1046696315308998374L;
                                                               break;
                                                            case 203944852:
                                                               var10001 = 22726L ^ -8383832207805591393L;
                                                               break;
                                                            case 595324832:
                                                            default:
                                                               switch (ewghpsnuxtikprom.intfxjihstfbuyra(var12)) {
                                                                  case 62371028:
                                                                     var12 ^= 18563 ^ 1649843753;
                                                                  case 739317927:
                                                                     var12 = 13053 ^ 1712514498 ^ var12;

                                                                     while (true) {
                                                                        long var68;
                                                                        int var45 = (var68 = Ꮸ - (14737L ^ -4293728499546928330L)) == 0L
                                                                           ? 0
                                                                           : (var68 < 0L ? -1 : 1);
                                                                        if (Ꮸ != (14737L ^ -4293728499546928330L)) {
                                                                           if (var45 == (11788 ^ 11789)) {
                                                                              this.logo = var1;
                                                                              var12 = 15642 ^ 1390944232 ^ var12;
                                                                              var10002 = Ꮸ;

                                                                              while (true) {
                                                                                 switch ((int)var10002) {
                                                                                    case -1355934562:
                                                                                       var10002 = 21096L ^ 7183952171932633359L;
                                                                                       break;
                                                                                    case -1176462614:
                                                                                       var10002 = 11834L ^ 4279649611670140923L;
                                                                                       break;
                                                                                    case 595324832:
                                                                                    default:
                                                                                       this.textureSize = var2;
                                                                                       var12 = 19823 ^ 1541273127 ^ var12;

                                                                                       while (true) {
                                                                                          long var69;
                                                                                          int var48 = (var69 = Ꮸ - (24992L ^ 6255748556458507559L)) == 0L
                                                                                             ? 0
                                                                                             : (var69 < 0L ? -1 : 1);
                                                                                          if (Ꮸ != (24992L ^ 6255748556458507559L)) {
                                                                                             if (var48
                                                                                                == "\u0000\u0000\u0000\u0000".length()
                                                                                                   >>> "\u0000\u0000".length()) {
                                                                                                this.logoSize = var3;
                                                                                                var12 = 31016 ^ 1310771164 ^ var12;
                                                                                                var10002 = Ꮸ;

                                                                                                while (true) {
                                                                                                   switch ((int)var10002) {
                                                                                                      case 595324832:
                                                                                                      default:
                                                                                                         this.padding = var4;
                                                                                                         var12 = 21210 ^ 1872989390 ^ var12;
                                                                                                         var10002 = Ꮸ;

                                                                                                         while (true) {
                                                                                                            switch ((int)var10002) {
                                                                                                               case 595324832:
                                                                                                               default:
                                                                                                                  this.gap = var5;
                                                                                                                  var12 = 1627 ^ 44291338 ^ var12;
                                                                                                                  var10002 = Ꮸ;

                                                                                                                  while (true) {
                                                                                                                     switch ((int)var10002) {
                                                                                                                        case -139760749:
                                                                                                                           var10002 = -2428966650308994216L
                                                                                                                              >>> "\u0000\u0000".length();
                                                                                                                           break;
                                                                                                                        case 147181275:
                                                                                                                           var10002 = 691172684803030596L
                                                                                                                              >>> "\u0000\u0000".length();
                                                                                                                           break;
                                                                                                                        case 211877151:
                                                                                                                           var10002 = 5927L
                                                                                                                              ^ -4840966173634369999L;
                                                                                                                           break;
                                                                                                                        case 595324832:
                                                                                                                        default:
                                                                                                                           this.title = var6;
                                                                                                                           var12 = 12586 ^ 2030760544 ^ var12;
                                                                                                                           if (var7 == null) {
                                                                                                                              var12 = 5164 ^ 96385960 ^ var12;
                                                                                                                              var14 = new byte[10139 ^ 10139];
                                                                                                                              var7 = new String(var14);
                                                                                                                              int var37 = 22172 ^ 1037999828;
                                                                                                                              var10002 = Ꮸ;

                                                                                                                              label194:
                                                                                                                              while (true) {
                                                                                                                                 switch ((int)var10002) {
                                                                                                                                    case 334786189:
                                                                                                                                       var10002 = 2632L
                                                                                                                                          ^ 8972595871054035820L;
                                                                                                                                       break;
                                                                                                                                    case 595324832:
                                                                                                                                    default:
                                                                                                                                       var12 = nunmpjtnmgykuwuy(
                                                                                                                                          var12, var37
                                                                                                                                       );
                                                                                                                                       break label194;
                                                                                                                                    case 1099131157:
                                                                                                                                       var10002 = 1369L
                                                                                                                                          ^ -5108609326199394357L;
                                                                                                                                       break;
                                                                                                                                    case 1615913171:
                                                                                                                                       var10002 = 15715L
                                                                                                                                          ^ -5337874709192014332L;
                                                                                                                                 }

                                                                                                                                 var10002 /= 22802L
                                                                                                                                    ^ 8923279093558708418L;
                                                                                                                              }
                                                                                                                           } else {
                                                                                                                              while (true) {
                                                                                                                                 long var70;
                                                                                                                                 int var56 = (
                                                                                                                                          var70 = Ꮸ
                                                                                                                                             - (
                                                                                                                                                11789L
                                                                                                                                                   ^ -5088354725998294342L
                                                                                                                                             )
                                                                                                                                       )
                                                                                                                                       == 0L
                                                                                                                                    ? 0
                                                                                                                                    : (var70 < 0L ? -1 : 1);
                                                                                                                                 if (Ꮸ
                                                                                                                                    != (
                                                                                                                                       11789L
                                                                                                                                          ^ -5088354725998294342L
                                                                                                                                    )) {
                                                                                                                                    if (var56
                                                                                                                                       == (26103 ^ 26102)) {
                                                                                                                                       var12 = nunmpjtnmgykuwuy(
                                                                                                                                          var12,
                                                                                                                                          11272 ^ 1756418751
                                                                                                                                       );
                                                                                                                                       var12 = 13033
                                                                                                                                          ^ 1355852690
                                                                                                                                          ^ var12;
                                                                                                                                       break;
                                                                                                                                    }

                                                                                                                                    int var57 = -868502496
                                                                                                                                       >>> "\u0000\u0000"
                                                                                                                                          .length();
                                                                                                                                 }
                                                                                                                              }
                                                                                                                           }

                                                                                                                           while (true) {
                                                                                                                              long var71;
                                                                                                                              int var58 = (
                                                                                                                                       var71 = Ꮸ
                                                                                                                                          - (
                                                                                                                                             882L
                                                                                                                                                ^ -7018385455931845993L
                                                                                                                                          )
                                                                                                                                    )
                                                                                                                                    == 0L
                                                                                                                                 ? 0
                                                                                                                                 : (var71 < 0L ? -1 : 1);
                                                                                                                              if (Ꮸ
                                                                                                                                 != (
                                                                                                                                    882L
                                                                                                                                       ^ -7018385455931845993L
                                                                                                                                 )) {
                                                                                                                                 if (var58 == (25387 ^ 25386)) {
                                                                                                                                    this.version = var7;
                                                                                                                                    var12 = -955545540
                                                                                                                                          >>> "\u0000\u0000"
                                                                                                                                             .length()
                                                                                                                                       ^ var12;

                                                                                                                                    while (true) {
                                                                                                                                       long var72;
                                                                                                                                       int var60 = (
                                                                                                                                                var72 = Ꮸ
                                                                                                                                                   - (
                                                                                                                                                      15169L
                                                                                                                                                         ^ -3851027953014953881L
                                                                                                                                                   )
                                                                                                                                             )
                                                                                                                                             == 0L
                                                                                                                                          ? 0
                                                                                                                                          : (
                                                                                                                                             var72 < 0L
                                                                                                                                                ? -1
                                                                                                                                                : 1
                                                                                                                                          );
                                                                                                                                       if (Ꮸ
                                                                                                                                          != (
                                                                                                                                             15169L
                                                                                                                                                ^ -3851027953014953881L
                                                                                                                                          )) {
                                                                                                                                          if (var60
                                                                                                                                             == (16583 ^ 16582)
                                                                                                                                             )
                                                                                                                                           {
                                                                                                                                             this.textColor = var8;
                                                                                                                                             var12 = 25830
                                                                                                                                                ^ 913770645
                                                                                                                                                ^ var12;
                                                                                                                                             return;
                                                                                                                                          }

                                                                                                                                          int var61 = 5394
                                                                                                                                             ^ -466467550;
                                                                                                                                       }
                                                                                                                                    }
                                                                                                                                 }

                                                                                                                                 int var59 = 12018
                                                                                                                                    ^ -1486785653;
                                                                                                                              }
                                                                                                                           }
                                                                                                                     }

                                                                                                                     var10002 /= 3394L ^ 202798627264808374L;
                                                                                                                  }
                                                                                                               case 1518291976:
                                                                                                                  var10002 = (31525L ^ -5600664112461662928L)
                                                                                                                     / (8807L ^ 6774109177729674167L);
                                                                                                            }
                                                                                                         }
                                                                                                      case 868471278:
                                                                                                         var10002 = 25383L ^ 974539555708248882L;
                                                                                                         break;
                                                                                                      case 986123977:
                                                                                                         var10002 = 12369L ^ 8677762205579009648L;
                                                                                                   }

                                                                                                   var10002 /= 11523L ^ -3384867906887692856L;
                                                                                                }
                                                                                             }

                                                                                             int var49 = 19689 ^ -1520427108;
                                                                                          }
                                                                                       }
                                                                                 }

                                                                                 var10002 /= 27486L ^ 8071301724805754212L;
                                                                              }
                                                                           }

                                                                           int var46 = 28748 ^ 459200748;
                                                                        }
                                                                     }
                                                                  case 760325789:
                                                                     continue label254;
                                                                  case 861666685:
                                                                  default:
                                                                     long var30 = Ꮸ;

                                                                     while (true) {
                                                                        switch ((int)var30) {
                                                                           case -291590800:
                                                                              var30 = (2272490744321953192L >>> "\u0000\u0000".length())
                                                                                 / (15058L ^ 22112809533224286L);
                                                                              break;
                                                                           case 595324832:
                                                                           default:
                                                                              IllegalAccessException var31 = new IllegalAccessException;

                                                                              while (true) {
                                                                                 long var73;
                                                                                 int var43 = (var73 = Ꮸ - (1167L ^ -7711547635702024569L)) == 0L
                                                                                    ? 0
                                                                                    : (var73 < 0L ? -1 : 1);
                                                                                 if (Ꮸ != (1167L ^ -7711547635702024569L)) {
                                                                                    if (var43 == (3019 ^ 3018)) {
                                                                                       var31./* $VF: Unable to resugar constructor */<init>();
                                                                                       throw var31;
                                                                                    }

                                                                                    int var44 = 972 ^ -469370489;
                                                                                 }
                                                                              }
                                                                        }
                                                                     }
                                                               }
                                                            case 1255129983:
                                                               var10001 = 2977563930865719184L >>> "\u0000\u0000".length();
                                                         }

                                                         var10001 /= -8273292857424523076L >>> "\u0000\u0000".length();
                                                      }
                                                   }
                                             }

                                             var10002 /= 3414L ^ -5220764305067182981L;
                                          }
                                       }

                                       int var41 = 26822 ^ -597242248;
                                    }
                                 }
                              case 1662345640:
                                 var10003 = 5419L ^ -85846332327736625L;
                                 break;
                              case 2067932016:
                                 var10003 = 16295L ^ 2113857027936342628L;
                           }

                           var10003 /= 7641L ^ -1447195709863684431L;
                        }
                  }

                  var10002 /= 30166L ^ 9149159465068111378L;
               }
         }

         var10001 /= 13573L ^ -2223470178440657059L;
      }
   }

   private static byte[] uzystqmnrrhfhww() {
      return new byte[5188 ^ 5188];
   }

   public ConfigBrandHeader(class_2960 var1, int var2, int var3, int var4, int var5, String var6, int var7) {
      int var10 = 16243 ^ 1094068657 ^ 32035 ^ 1912187275;
      byte[] var12 = new byte["".length() >>> "\u0000\u0000".length()];
      String var10007 = new String(var12);
      int var10009 = 4075 ^ 1977953095;
      long var10010 = Ꮸ;

      while (true) {
         switch ((int)var10010) {
            case -1899099615:
               var10010 = -6579328236110385704L >>> "\u0000\u0000".length();
               break;
            case 357823737:
               var10010 = 12091L ^ -2907358970541160269L;
               break;
            case 451442221:
               var10010 = 28037L ^ -6313364247797175658L;
               break;
            case 595324832:
            default:
               this(var1, var2, var3, var4, var5, var6, var10007, var7, var10009);
               int var10001 = -407449700 >>> "\u0000\u0000".length();
               long var10002 = Ꮸ;

               while (true) {
                  switch ((int)var10002) {
                     case -252238193:
                        var10002 = 1122L ^ 1716218188187954318L;
                        break;
                     case 595324832:
                     default:
                        var10 = nunmpjtnmgykuwuy(var10, var10001);
                        int var10000 = 19898 ^ 1782449530;
                        var10001 = 2497 ^ 968131989;
                        var12 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()];
                        var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(16095 ^ -16059);
                        var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(192 >>> "\u0000\u0000".length());
                        var12[31087 ^ 31086] = (byte)(212 >>> "\u0000\u0000".length());
                        var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(224 >>> "\u0000\u0000".length());
                        var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(18336
                           ^ 18321);
                        var12[18855 ^ 18855] = (byte)(196 >>> "\u0000\u0000".length());
                        var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(22193 ^ 22148);
                        var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
                              .length()
                           >>> "\u0000\u0000".length()] = (byte)(6220 ^ 6264);
                        var12[14410 ^ 14403] = (byte)(228 >>> "\u0000\u0000".length());
                        var12[12988 ^ 12984] = (byte)(17030 ^ 17078);
                        var12["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(32153 ^ 32171);
                        String var22 = new String(var12);
                        long var10003 = Ꮸ;

                        while (true) {
                           switch ((int)var10003) {
                              case -117746219:
                                 var10003 = 25662L ^ 6844775904253543927L;
                                 break;
                              case 595324832:
                              default:
                                 var10 = var10000 ^ var10001 ^ Integer.parseInt(var22);
                                 var10001 = 3507 ^ 1285172403;
                                 var10002 = Ꮸ;

                                 while (true) {
                                    switch ((int)var10002) {
                                       case 32815658:
                                          var10002 = 2370L ^ -6090445061082337268L;
                                          break;
                                       case 284240084:
                                          var10002 = 13127L ^ 3496494392962739991L;
                                          break;
                                       case 595324832:
                                       default:
                                          var10001 ^= QCQGQ61eSj;
                                          var10002 = Ꮸ;

                                          while (true) {
                                             switch ((int)var10002) {
                                                case -1229916208:
                                                   var10002 = 4613L ^ -5762767070190410463L;
                                                   break;
                                                case -229555812:
                                                   var10002 = 6339L ^ 5274827170342230787L;
                                                   break;
                                                case 595324832:
                                                default:
                                                   this.hudP3HPo1O = var10001;
                                                   var10 = 14375 ^ 1307011766 ^ var10;
                                                   var10 = 1451998268 >>> "\u0000\u0000".length() ^ var10;
                                                   return;
                                                case 1791159914:
                                                   var10002 = 20255L ^ -1301348389797772401L;
                                             }

                                             var10002 /= 11461L ^ 5203478811700077151L;
                                          }
                                    }

                                    var10002 /= 31673L ^ -8314884610295062564L;
                                 }
                              case 1474718567:
                                 var10003 = 22462L ^ -6204586192562377018L;
                           }

                           var10003 /= 20083L ^ -3225804388547884979L;
                        }
                     case 1953817594:
                        var10002 = 28127L ^ -3973363270754896186L;
                  }

                  var10002 /= 30810L ^ 8178753009412331408L;
               }
         }

         var10010 /= 3300L ^ -1389121712714291200L;
      }
   }
}
