package com.soundify.client;

import com.soundify.SoundifyReborn;
import com.soundify.client.performance.SoundifyPerformanceMetrics;
import com.soundify.security.NetworkUtils;
import hqbjdypprvhbrvmb.ewghpsnuxtikprom;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.function.ToLongFunction;
import org.slf4j.Logger;

public final class SoundifyClientScheduler {
   private static long currentTick;
   private transient int fmMwn7Cnn0;
   private static long nextSequence;
   private static int Flzv4vrlZV;
   private static final PriorityQueue<SoundifyClientScheduler.ScheduledTask> TASKS;
   private static final Map<String, SoundifyClientScheduler.ScheduledTask> KEYED_TASKS;
   private static String rbwlapdslb = ByteBuffer.wrap(aaodlzozdbvtwxi()).asCharBuffer().toString();

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static void clearForTests() {
      int var4 = 886267009 ^ 802241976 ^ 137354596;
      var4 = 1126367258 ^ var4;
      PriorityQueue var0 = TASKS;
      synchronized (TASKS){} // $VF: monitorenter 
      var4 = 1434957700 ^ var4;

      try {
         TASKS.clear();
         var4 ^= 1527454467;
         KEYED_TASKS.clear();
         var4 ^= 248807256;
         currentTick = 0L;
         var4 ^= 923928202;
         nextSequence = 0L;
         var4 ^= 260283400;
         // $VF: monitorexit
         var4 ^= 1318775441;
      } catch (Throwable var6) {
         Throwable var10000 = var6;
         var4 = switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var4)) {
            case -2102166334 -> 603692876 ^ var4;
            case -200243710 -> 758112276 ^ var4;
            case 742940184 -> 1982135063 ^ var4;
            case 975390867 -> wjuoreynbznibhgm(var4, 350853574);
            case 1178577107 -> 459933134 ^ var4;
            default -> throw new RuntimeException("Error in hash");
         };

         while (true) {
            try {
               Throwable var1 = var10000;
               // $VF: monitorexit
               var4 ^= 1380964206;
               throw var1;
            } catch (Throwable var5) {
               var10000 = var5;
               switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var4)) {
                  case -1653635421:
                     var4 ^= 0;
                     break;
                  default:
                     throw new IOException("Error in hash");
               }
            }
         }
      }

      var4 = 1934448252 ^ var4;
   }

   public static void schedule(int var0, Runnable var1) {
      int var4 = 1157136386 ^ 542266985 ^ 137354596;
      var4 = 1764281862 ^ var4;
      schedule(null, var0, var1);
      var4 = 1221217957 ^ var4;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void schedule(String var0, int var1, Runnable var2) {
      int var15 = 39050528 ^ 1542685517 ^ 137354596;
      var15 = 620863334 ^ var15;
      if (var2 == null) {
         var15 = 2093129596 ^ var15;
      } else {
         var15 = wjuoreynbznibhgm(var15, 1032081532);
         PriorityQueue var3 = TASKS;
         synchronized (TASKS){} // $VF: monitorenter 
         var15 = 1730907322 ^ var15;

         label144: {
            Throwable var10000;
            label135: {
               label134: {
                  label133: {
                     label132: {
                        label131: {
                           label130: {
                              label129: {
                                 label128: {
                                    label127: {
                                       label126: {
                                          label145: {
                                             label124: {
                                                label123: {
                                                   try {
                                                      if (var0 == null) {
                                                         break label123;
                                                      }

                                                      var15 ^= 1470937059;
                                                      Object var5 = KEYED_TASKS.remove(var0);
                                                      var15 ^= 608832950;
                                                      if ((SoundifyClientScheduler.ScheduledTask)var5 != null) {
                                                         var15 ^= 940035858;
                                                         boolean var6 = TASKS.remove((SoundifyClientScheduler.ScheduledTask)var5);
                                                         var15 ^= 1690271273;
                                                         break label124;
                                                      }
                                                   } catch (Throwable var19) {
                                                      var10000 = var19;
                                                      switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var15)) {
                                                         case -1544198823:
                                                            break label145;
                                                         case -865355181:
                                                            break label132;
                                                         case -433687031:
                                                            break label134;
                                                         case -298067998:
                                                            break label126;
                                                         case 201219640:
                                                            break label131;
                                                         case 429772945:
                                                            break label128;
                                                         case 511018347:
                                                            break label127;
                                                         case 772124531:
                                                            break label129;
                                                         case 983028369:
                                                            break label130;
                                                         case 1896744265:
                                                            break label133;
                                                         default:
                                                            throw new IllegalAccessException("Error in hash");
                                                      }
                                                   }

                                                   var15 ^= 1555607867;
                                                   break label124;
                                                }

                                                var15 = wjuoreynbznibhgm(var15, 794692462);
                                             }

                                             label112: {
                                                try {
                                                   var15 ^= 889284460;
                                                   int var9 = Math.max(1, var1);
                                                   long var10 = nextSequence++;
                                                   SoundifyClientScheduler.ScheduledTask var12 = new SoundifyClientScheduler.ScheduledTask(
                                                      var0, currentTick + var9, var10, var2, 1989294968
                                                   );
                                                   var15 ^= 1471159302;
                                                   boolean var7 = TASKS.add(var12);
                                                   var15 ^= 1594523244;
                                                   if (var0 != null) {
                                                      var15 ^= 462828691;
                                                      Object var8 = KEYED_TASKS.put(var0, var12);
                                                      var15 ^= 73482304;
                                                      break label112;
                                                   }
                                                } catch (Throwable var18) {
                                                   var10000 = var18;
                                                   switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var15)) {
                                                      case -1544198823:
                                                         break label145;
                                                      case -865355181:
                                                         break label132;
                                                      case -433687031:
                                                         break label134;
                                                      case -298067998:
                                                         break label126;
                                                      case 201219640:
                                                         break label131;
                                                      case 429772945:
                                                         break label128;
                                                      case 511018347:
                                                         break label127;
                                                      case 772124531:
                                                         break label129;
                                                      case 983028369:
                                                         break label130;
                                                      case 1896744265:
                                                         break label133;
                                                      default:
                                                         throw new IllegalAccessException("Error in hash");
                                                   }
                                                }

                                                label106:
                                                while (true) {
                                                   switch (ewghpsnuxtikprom.intfxjihstfbuyra(var15)) {
                                                      case 96300113:
                                                         var15 ^= 536310995;
                                                         break label106;
                                                      case 505320930:
                                                         break;
                                                      case 1182369169:
                                                         break label106;
                                                      case 1257961418:
                                                      default:
                                                         throw new RuntimeException();
                                                   }
                                                }
                                             }

                                             try {
                                                // $VF: monitorexit
                                                var15 ^= 1530773904;
                                                break label144;
                                             } catch (Throwable var17) {
                                                var10000 = var17;
                                                switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var15)) {
                                                   case -1544198823:
                                                      break;
                                                   case -865355181:
                                                      break label132;
                                                   case -433687031:
                                                      break label134;
                                                   case -298067998:
                                                      break label126;
                                                   case 201219640:
                                                      break label131;
                                                   case 429772945:
                                                      break label128;
                                                   case 511018347:
                                                      break label127;
                                                   case 772124531:
                                                      break label129;
                                                   case 983028369:
                                                      break label130;
                                                   case 1896744265:
                                                      break label133;
                                                   default:
                                                      throw new IllegalAccessException("Error in hash");
                                                }
                                             }
                                          }

                                          var15 = wjuoreynbznibhgm(var15, 1865776703);
                                          break label135;
                                       }

                                       var15 = 109881448 ^ var15;
                                       break label135;
                                    }

                                    var15 = 948265529 ^ var15;
                                    break label135;
                                 }

                                 var15 = wjuoreynbznibhgm(var15, 2021156998);
                                 break label135;
                              }

                              var15 = 1049323386 ^ var15;
                              break label135;
                           }

                           var15 = 2082023622 ^ var15;
                           break label135;
                        }

                        var15 = 1513363795 ^ var15;
                        break label135;
                     }

                     var15 = wjuoreynbznibhgm(var15, 583443934);
                     break label135;
                  }

                  var15 = 1969885757 ^ var15;
                  break label135;
               }

               var15 = 1737432149 ^ var15;
            }

            while (true) {
               try {
                  Throwable var4 = var10000;
                  // $VF: monitorexit
                  var15 ^= 471685832;
                  throw var4;
               } catch (Throwable var16) {
                  var10000 = var16;
                  switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var15)) {
                     case -631335774:
                        var15 ^= 0;
                        break;
                     default:
                        throw new IOException("Error in hash");
                  }
               }
            }
         }

         var15 = 786812178 ^ var15;
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void onClientTick() {
      int var30 = 441020136 ^ 111969863 ^ 137354596;
      var30 = 1944604216 ^ var30;
      ArrayList var0 = null;
      var30 = 1101742378 ^ var30;
      PriorityQueue var1 = TASKS;
      synchronized (TASKS){} // $VF: monitorenter 
      var30 = 2109162756 ^ var30;

      label283: {
         Throwable var10000;
         label274: {
            label273: {
               label272: {
                  label271: {
                     label270: {
                        label269: {
                           label268: {
                              label267: {
                                 label266: {
                                    label265: {
                                       label264: {
                                          label263: {
                                             label262: {
                                                label261: {
                                                   label260: {
                                                      label259: {
                                                         label284: {
                                                            try {
                                                               currentTick++;
                                                               var30 ^= 1260095986;
                                                               var30 ^= 1053199372;
                                                               var30 ^= 1521690203;
                                                               SoundifyPerformanceMetrics.recordQueueSize(ifsweeitxt(kmfxuyrxnpnjzly(), var30), TASKS.size());
                                                               var30 ^= 2034351084;
                                                            } catch (Throwable var35) {
                                                               var10000 = var35;
                                                               switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var30)) {
                                                                  case -2127580808:
                                                                     break label262;
                                                                  case -1786566270:
                                                                     break label269;
                                                                  case -1573861968:
                                                                     break label263;
                                                                  case -1568480317:
                                                                     break label273;
                                                                  case -1557907630:
                                                                     break label259;
                                                                  case -1424767141:
                                                                     break label264;
                                                                  case -1151001744:
                                                                     break label265;
                                                                  case -638320918:
                                                                     break label266;
                                                                  case 32678040:
                                                                     break label267;
                                                                  case 242416611:
                                                                     break label272;
                                                                  case 257010115:
                                                                     break label270;
                                                                  case 909026417:
                                                                     break label271;
                                                                  case 1705158609:
                                                                     break label268;
                                                                  case 1706851129:
                                                                     break label260;
                                                                  case 1754217632:
                                                                     break label284;
                                                                  case 1998311705:
                                                                     break label261;
                                                                  default:
                                                                     throw new RuntimeException("Error in hash");
                                                               }
                                                            }

                                                            label256:
                                                            while (true) {
                                                               Object var10;
                                                               label254: {
                                                                  label253: {
                                                                     label252: {
                                                                        label251: {
                                                                           try {
                                                                              PriorityQueue var3 = TASKS;
                                                                              boolean var4 = var3.isEmpty();
                                                                              if (var4) {
                                                                                 break label252;
                                                                              }

                                                                              var30 ^= 1828442796;
                                                                              PriorityQueue var5 = TASKS;
                                                                              Object var6 = var5.peek();
                                                                              long var7 = ((SoundifyClientScheduler.ScheduledTask)var6).dueTick;
                                                                              long var24 = currentTick;
                                                                              if (var7 <= var24) {
                                                                                 var30 ^= 861556744;
                                                                                 PriorityQueue var9 = TASKS;
                                                                                 var10 = var9.poll();
                                                                                 var30 ^= 1172096606;
                                                                                 String var11 = ((SoundifyClientScheduler.ScheduledTask)var10).key;
                                                                                 if (var11 == null) {
                                                                                    break label251;
                                                                                 }

                                                                                 var30 ^= 1004219401;
                                                                                 Map var12 = KEYED_TASKS;
                                                                                 String var21 = ((SoundifyClientScheduler.ScheduledTask)var10).key;
                                                                                 var30 ^= 252829;
                                                                                 Object var13 = var12.get(var21);
                                                                                 if (var13 != (SoundifyClientScheduler.ScheduledTask)var10) {
                                                                                    break label253;
                                                                                 }

                                                                                 var30 ^= 175210612;
                                                                                 Map var14 = KEYED_TASKS;
                                                                                 String var22 = ((SoundifyClientScheduler.ScheduledTask)var10).key;
                                                                                 Object var15 = var14.remove(var22);
                                                                                 var30 ^= 654016669;
                                                                                 break label254;
                                                                              }
                                                                           } catch (Throwable var37) {
                                                                              var10000 = var37;
                                                                              switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var30)) {
                                                                                 case -2127580808:
                                                                                    break label262;
                                                                                 case -1786566270:
                                                                                    break label269;
                                                                                 case -1573861968:
                                                                                    break label263;
                                                                                 case -1568480317:
                                                                                    break label273;
                                                                                 case -1557907630:
                                                                                    break label259;
                                                                                 case -1424767141:
                                                                                    break label264;
                                                                                 case -1151001744:
                                                                                    break label265;
                                                                                 case -638320918:
                                                                                    break label266;
                                                                                 case 32678040:
                                                                                    break label267;
                                                                                 case 242416611:
                                                                                    break label272;
                                                                                 case 257010115:
                                                                                    break label270;
                                                                                 case 909026417:
                                                                                    break label271;
                                                                                 case 1705158609:
                                                                                    break label268;
                                                                                 case 1706851129:
                                                                                    break label260;
                                                                                 case 1754217632:
                                                                                    break label284;
                                                                                 case 1998311705:
                                                                                    break label261;
                                                                                 default:
                                                                                    throw new RuntimeException("Error in hash");
                                                                              }
                                                                           }

                                                                           var30 ^= 898544594;
                                                                           break;
                                                                        }

                                                                        var30 = wjuoreynbznibhgm(var30, 391313277);
                                                                        break label254;
                                                                     }

                                                                     var30 = wjuoreynbznibhgm(var30, 1500864894);
                                                                     break;
                                                                  }

                                                                  var30 = wjuoreynbznibhgm(var30, 747241705);
                                                               }

                                                               label234: {
                                                                  try {
                                                                     if (var0 == null) {
                                                                        var30 ^= 343428261;
                                                                        ArrayList var16 = new ArrayList();
                                                                        var0 = var16;
                                                                        var30 ^= 1971865546;
                                                                        break label234;
                                                                     }
                                                                  } catch (Throwable var36) {
                                                                     var10000 = var36;
                                                                     switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var30)) {
                                                                        case -2127580808:
                                                                           break label262;
                                                                        case -1786566270:
                                                                           break label269;
                                                                        case -1573861968:
                                                                           break label263;
                                                                        case -1568480317:
                                                                           break label273;
                                                                        case -1557907630:
                                                                           break label259;
                                                                        case -1424767141:
                                                                           break label264;
                                                                        case -1151001744:
                                                                           break label265;
                                                                        case -638320918:
                                                                           break label266;
                                                                        case 32678040:
                                                                           break label267;
                                                                        case 242416611:
                                                                           break label272;
                                                                        case 257010115:
                                                                           break label270;
                                                                        case 909026417:
                                                                           break label271;
                                                                        case 1705158609:
                                                                           break label268;
                                                                        case 1706851129:
                                                                           break label260;
                                                                        case 1754217632:
                                                                           break label284;
                                                                        case 1998311705:
                                                                           break label261;
                                                                        default:
                                                                           throw new RuntimeException("Error in hash");
                                                                     }
                                                                  }

                                                                  var30 = wjuoreynbznibhgm(var30, 1643121519);
                                                               }

                                                               try {
                                                                  Runnable var23 = ((SoundifyClientScheduler.ScheduledTask)var10).task;
                                                                  boolean var17 = var0.add(var23);
                                                                  var30 ^= 346826647;
                                                               } catch (Throwable var34) {
                                                                  var10000 = var34;
                                                                  switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var30)) {
                                                                     case -2127580808:
                                                                        break label262;
                                                                     case -1786566270:
                                                                        break label269;
                                                                     case -1573861968:
                                                                        break label263;
                                                                     case -1568480317:
                                                                        break label273;
                                                                     case -1557907630:
                                                                        break label259;
                                                                     case -1424767141:
                                                                        break label264;
                                                                     case -1151001744:
                                                                        break label265;
                                                                     case -638320918:
                                                                        break label266;
                                                                     case 32678040:
                                                                        break label267;
                                                                     case 242416611:
                                                                        break label272;
                                                                     case 257010115:
                                                                        break label270;
                                                                     case 909026417:
                                                                        break label271;
                                                                     case 1705158609:
                                                                        break label268;
                                                                     case 1706851129:
                                                                        break label260;
                                                                     case 1754217632:
                                                                        break label284;
                                                                     case 1998311705:
                                                                        break label261;
                                                                     default:
                                                                        throw new RuntimeException("Error in hash");
                                                                  }
                                                               }

                                                               while (true) {
                                                                  switch (ewghpsnuxtikprom.intfxjihstfbuyra(var30)) {
                                                                     case 57589541:
                                                                        var30 ^= 2020843391;
                                                                        continue label256;
                                                                     case 1040971600:
                                                                     default:
                                                                        throw new IOException();
                                                                     case 1114784792:
                                                                        continue label256;
                                                                     case 2134409501:
                                                                  }
                                                               }
                                                            }

                                                            try {
                                                               // $VF: monitorexit
                                                               var30 ^= 1049053154;
                                                               break label283;
                                                            } catch (Throwable var33) {
                                                               var10000 = var33;
                                                               switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var30)) {
                                                                  case -2127580808:
                                                                     break label262;
                                                                  case -1786566270:
                                                                     break label269;
                                                                  case -1573861968:
                                                                     break label263;
                                                                  case -1568480317:
                                                                     break label273;
                                                                  case -1557907630:
                                                                     break label259;
                                                                  case -1424767141:
                                                                     break label264;
                                                                  case -1151001744:
                                                                     break label265;
                                                                  case -638320918:
                                                                     break label266;
                                                                  case 32678040:
                                                                     break label267;
                                                                  case 242416611:
                                                                     break label272;
                                                                  case 257010115:
                                                                     break label270;
                                                                  case 909026417:
                                                                     break label271;
                                                                  case 1705158609:
                                                                     break label268;
                                                                  case 1706851129:
                                                                     break label260;
                                                                  case 1754217632:
                                                                     break;
                                                                  case 1998311705:
                                                                     break label261;
                                                                  default:
                                                                     throw new RuntimeException("Error in hash");
                                                               }
                                                            }
                                                         }

                                                         var30 = 331366643 ^ var30;
                                                         break label274;
                                                      }

                                                      var30 = 1253384589 ^ var30;
                                                      break label274;
                                                   }

                                                   var30 = 845555712 ^ var30;
                                                   break label274;
                                                }

                                                var30 = 808639812 ^ var30;
                                                break label274;
                                             }

                                             var30 = 250892616 ^ var30;
                                             break label274;
                                          }

                                          var30 = 177717201 ^ var30;
                                          break label274;
                                       }

                                       var30 = wjuoreynbznibhgm(var30, 1806950284);
                                       break label274;
                                    }

                                    var30 = 163382281 ^ var30;
                                    break label274;
                                 }

                                 var30 = wjuoreynbznibhgm(var30, 1173346490);
                                 break label274;
                              }

                              var30 = 519041908 ^ var30;
                              break label274;
                           }

                           var30 = wjuoreynbznibhgm(var30, 845542301);
                           break label274;
                        }

                        var30 = 1281475159 ^ var30;
                        break label274;
                     }

                     var30 = wjuoreynbznibhgm(var30, 2134610527);
                     break label274;
                  }

                  var30 = 940864489 ^ var30;
                  break label274;
               }

               var30 = 2132801563 ^ var30;
               break label274;
            }

            var30 = wjuoreynbznibhgm(var30, 1786903327);
         }

         while (true) {
            try {
               Throwable var2 = var10000;
               // $VF: monitorexit
               var30 ^= 2089023272;
               throw var2;
            } catch (Throwable var31) {
               var10000 = var31;
               switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var30)) {
                  case -158516424:
                     var30 ^= 0;
                     break;
                  default:
                     throw new IllegalAccessException("Error in hash");
               }
            }
         }
      }

      var30 = 1684346064 ^ var30;
      if (var0 == null) {
         var30 = 74958431 ^ var30;
      } else {
         label104:
         while (true) {
            switch (ewghpsnuxtikprom.intfxjihstfbuyra(var30)) {
               case 203763924:
                  var30 ^= 888290188;
                  break label104;
               case 1296480042:
               default:
                  throw new IOException();
               case 1502817187:
                  break;
               case 1591772160:
                  break label104;
            }
         }

         Iterator var26 = var0.iterator();
         var30 = 1015994315 ^ var30;

         while (true) {
            boolean var18 = var26.hasNext();
            if (!var18) {
               var30 = 70431978 ^ var30;
               return;
            }

            var30 = 1518478357 ^ var30;
            Object var19 = var26.next();
            var30 = 1168241185 ^ var30;

            label94: {
               try {
                  ((Runnable)var19).run();
                  var30 ^= 179851356;
               } catch (RuntimeException var32) {
                  switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var30)) {
                     case -825262760:
                        var30 = wjuoreynbznibhgm(var30, 634891807);
                        var30 = 1775871749 ^ var30;
                        Logger var20 = SoundifyReborn.LOGGER;
                        var20.warn(ifsweeitxt(moobaqwvfodrrbw(), var30), var32);
                        var30 = 777888080 ^ var30;
                        break label94;
                     default:
                        throw new IllegalAccessException("Error in hash");
                  }
               }

               label89:
               while (true) {
                  switch (ewghpsnuxtikprom.intfxjihstfbuyra(var30)) {
                     case 93155471:
                        var30 ^= 1760294934;
                     case 1423015079:
                        break label89;
                     case 1480196745:
                     default:
                        throw new IOException();
                     case 1501324154:
                  }
               }
            }

            var30 = wjuoreynbznibhgm(var30, 2104524414);
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void cancel(String var0) {
      int var7 = 1257174465 ^ 969381778 ^ 137354596;
      var7 = 1133529239 ^ var7;
      if (var0 == null) {
         var7 = 212830985 ^ var7;
      } else {
         label83:
         while (true) {
            switch (ewghpsnuxtikprom.intfxjihstfbuyra(var7)) {
               case 228869968:
                  var7 ^= 1353257657;
               case 1416967307:
                  PriorityQueue var1 = TASKS;
                  synchronized (TASKS){} // $VF: monitorenter 
                  var7 = 651378763 ^ var7;

                  Throwable var10000;
                  label77: {
                     label76: {
                        label75: {
                           label74: {
                              label73: {
                                 label72: {
                                    try {
                                       Object var3 = KEYED_TASKS.remove(var0);
                                       var7 ^= 1579540921;
                                       if ((SoundifyClientScheduler.ScheduledTask)var3 != null) {
                                          var7 ^= 902645571;
                                          boolean var4 = TASKS.remove((SoundifyClientScheduler.ScheduledTask)var3);
                                          var7 ^= 2131809437;
                                          break label72;
                                       }
                                    } catch (Throwable var10) {
                                       var10000 = var10;
                                       switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var7)) {
                                          case -2041960616:
                                             break label75;
                                          case -794379862:
                                             break label76;
                                          case 673193281:
                                             break label73;
                                          case 2003118738:
                                             break label74;
                                          default:
                                             throw new RuntimeException("Error in hash");
                                       }
                                    }

                                    label71:
                                    while (true) {
                                       switch (ewghpsnuxtikprom.intfxjihstfbuyra(var7)) {
                                          case 8774990:
                                             var7 ^= 1256035294;
                                             break label71;
                                          case 1026133425:
                                          default:
                                             throw new RuntimeException();
                                          case 1332400623:
                                             break;
                                          case 1348261260:
                                             break label71;
                                       }
                                    }
                                 }

                                 try {
                                    // $VF: monitorexit
                                    var7 ^= 905357613;
                                    break label83;
                                 } catch (Throwable var9) {
                                    var10000 = var9;
                                    switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var7)) {
                                       case -2041960616:
                                          break label75;
                                       case -794379862:
                                          break label76;
                                       case 673193281:
                                          break;
                                       case 2003118738:
                                          break label74;
                                       default:
                                          throw new RuntimeException("Error in hash");
                                    }
                                 }
                              }

                              var7 = wjuoreynbznibhgm(var7, 836044342);
                              break label77;
                           }

                           var7 = 1513988300 ^ var7;
                           break label77;
                        }

                        var7 = 68698485 ^ var7;
                        break label77;
                     }

                     var7 = wjuoreynbznibhgm(var7, 1321587371);
                  }

                  while (true) {
                     try {
                        Throwable var2 = var10000;
                        // $VF: monitorexit
                        var7 ^= 1806304188;
                        throw var2;
                     } catch (Throwable var8) {
                        var10000 = var8;
                        switch (ewghpsnuxtikprom.ssqvvuaocmkhnmrz(var7)) {
                           case -1501025040:
                              var7 ^= 0;
                              break;
                           default:
                              throw new IllegalAccessException("Error in hash");
                        }
                     }
                  }
               case 267766256:
                  break;
               case 1850145356:
               default:
                  throw new RuntimeException();
            }
         }

         var7 = 1754087325 ^ var7;
      }
   }

   public static String ifsweeitxt(byte[] var0, int var1) {
      byte[] var2 = Integer.toString(var1).getBytes();
      byte var6 = var0[0];
      byte var9 = var0[1];
      byte var10 = var0[2];
      byte var11 = var0[3];
      byte var7 = var0[4];
      byte var12 = var0[5];
      byte var13 = var0[6];
      byte var14 = var0[7];
      int var3 = (var7 & 255) << 24 | (var12 & 255) << 16 | (var13 & 255) << 8 | var14 & 255;
      Charset var15 = StandardCharsets.UTF_16BE;
      byte[] var4 = rbwlapdslb.substring(var3, var3 + ((var6 & 255) << 24 | (var9 & 255) << 16 | (var10 & 255) << 8 | var11 & 255)).getBytes(var15);

      for (int var5 = 0; var5 < var4.length; var5++) {
         byte var16 = var4[var5];
         int var19 = var5 % var2.length;
         byte var18 = var2[var19];
         int var17 = var16 ^ var18;
         var4[var5] = (byte)var17;
      }

      String var8 = new String(var4, StandardCharsets.UTF_16BE);
      return NetworkUtils.filterUiText(NetworkUtils.filterUiText(var8));
   }

   static {
      int var9 = 1417155307 ^ 959067992 ^ Integer.parseInt("1203762224");
      int var6 = new Random(-3501808408101159035L).nextInt();
      Flzv4vrlZV = -2069018062 ^ var6;
      var9 = 8156876 ^ var9;
      var9 = 1079832869 ^ var9;
      Comparator var3 = Comparator.comparingLong(var0x -> {
         int var3x = 1203973874 ^ 2037281965 ^ 137354596;
         var3x = 1374986901 ^ var3x;
         return var0x.dueTick;
      });
      ToLongFunction var1 = var0x -> {
         int var3x = 875751334 ^ 1764178780 ^ 137354596;
         var3x = 2102495780 ^ var3x;
         return var0x.sequence;
      };
      var9 = 97966720 ^ var9;
      PriorityQueue var0 = new PriorityQueue(var3.thenComparingLong(var1));
      TASKS = var0;
      var9 = 2026881071 ^ var9;
      HashMap var2 = new HashMap();
      KEYED_TASKS = var2;
   }

   private static byte[] kmfxuyrxnpnjzly() {
      return new byte[]{0, 0, 0, 15, 0, 0, 0, 28};
   }

   private static byte[] aaodlzozdbvtwxi() {
      return new byte[]{
         49,
         103,
         52,
         83,
         50,
         89,
         50,
         83,
         53,
         83,
         49,
         65,
         52,
         92,
         50,
         84,
         50,
         82,
         53,
         23,
         49,
         87,
         52,
         92,
         50,
         88,
         50,
         83,
         53,
         89,
         49,
         64,
         52,
         16,
         50,
         69,
         50,
         87,
         53,
         68,
         49,
         95,
         52,
         16,
         50,
         87,
         50,
         87,
         53,
         94,
         49,
         88,
         52,
         85,
         50,
         85,
         49,
         74,
         53,
         82,
         52,
         90,
         51,
         83,
         48,
         92,
         49,
         76,
         53,
         93,
         52,
         87,
         51,
         68,
         48,
         22,
         49,
         77,
         53,
         80,
         52,
         65,
         51,
         93,
         48,
         75
      };
   }

   private static byte[] moobaqwvfodrrbw() {
      return new byte[]{0, 0, 0, 28, 0, 0, 0, 0};
   }

   private static int wjuoreynbznibhgm(int var0, int var1) {
      return var1 ^ var0;
   }

   private SoundifyClientScheduler() {
      int var3 = 2133825707 ^ 1262410598;
      super();
      var3 = wjuoreynbznibhgm(var3, 2079644475);
      var3 = 1850872438 ^ 1711832752 ^ Integer.parseInt("1203762224");
      this.fmMwn7Cnn0 = 272791606 ^ Flzv4vrlZV;
      var3 = wjuoreynbznibhgm(var3, 1611128092);
      var3 = 1747709116 ^ var3;
   }

   private static final class ScheduledTask {
      private final long dueTick;
      private static int NCFxsZDJZs;
      private final String key;
      private final Runnable task;
      private final long sequence;
      private transient int 72MBTxTnuI;

      static {
         int var3 = new Random(-1228998197547973637L).nextInt();
         NCFxsZDJZs = 1873670029 ^ var3;
      }

      private ScheduledTask(String var1, long var2, long var4, Runnable var6, int var7) {
         int var10 = 1591879629 ^ 1538727785;
         super();
         var10 = onwxfaqlenctogbb(var10, 2124845318);
         var10 = 814810344 ^ 710884321 ^ Integer.parseInt("397389267") ^ var7;
         this.72MBTxTnuI = 989756356 ^ NCFxsZDJZs;

         while (true) {
            switch (ewghpsnuxtikprom.intfxjihstfbuyra(var10)) {
               case 2646874:
                  var10 ^= 622694937;
               case 1311771727:
                  var10 = 671065172 ^ var10;
                  this.key = var1;
                  var10 = 1904064500 ^ var10;
                  this.dueTick = var2;
                  var10 = 130353779 ^ var10;
                  this.sequence = var4;
                  var10 = 624441686 ^ var10;
                  this.task = var6;
                  var10 = 939870028 ^ var10;
                  return;
               case 622630393:
               default:
                  throw new RuntimeException();
               case 679168529:
            }
         }
      }

      private static int onwxfaqlenctogbb(int var0, int var1) {
         return var1 ^ var0;
      }
   }
}
