package dev.nebula.client.streamruntime;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public final class StreamRequestRules {
   private StreamRequestRules() {
   }

   public static boolean isValidYoutubeVideoId(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.trim();
      if (var1.length() != 11) {
         return false;
      }

      for (int var2 = 0; var2 < 11; var2++) {
         char var3 = var1.charAt(var2);
         boolean var4 = var3 >= 'A' && var3 <= 'Z' || var3 >= 'a' && var3 <= 'z' || var3 >= '0' && var3 <= '9' || var3 == '-' || var3 == '_';
         if (!var4) {
            return false;
         }
      }

      return true;
   }

   public static String extractYoutubeVideoIdFromQuery(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String[] var1 = var0.trim().split("\\s+");

         for (String var5 : var1) {
            if (var5 != null && !var5.isEmpty()) {
               String var6 = var5.toLowerCase(Locale.ROOT);
               if (var6.contains("youtube.com") || var6.contains("youtu.be")) {
                  String var7 = stripTrailingPunctuation(var5);
                  String var8 = extractFromSingleUrl(var7);
                  if (!var8.isEmpty()) {
                     return var8;
                  }
               }
            }
         }

         return "";
      } else {
         return "";
      }
   }

   private static String stripTrailingPunctuation(String var0) {
      int var1;
      for (var1 = var0.length(); var1 > 0; var1--) {
         char var2 = var0.charAt(var1 - 1);
         if (var2 != ')' && var2 != ']' && var2 != ',' && var2 != '.' && var2 != ';' && var2 != '>' && var2 != '"' && var2 != '\'') {
            break;
         }
      }

      return var0.substring(0, var1);
   }

   private static String extractFromSingleUrl(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            int var1 = var0.indexOf(63);
            if (var1 >= 0 && var1 + 1 < var0.length()) {
               String var2 = var0.substring(var1 + 1);
               int var3 = var2.indexOf(35);
               if (var3 >= 0) {
                  var2 = var2.substring(0, var3);
               }

               for (String var7 : var2.split("&")) {
                  int var8 = var7.indexOf(61);
                  if (var8 > 0) {
                     String var9 = var7.substring(0, var8).trim().toLowerCase(Locale.ROOT);
                     if ("v".equals(var9)) {
                        String var10 = URLDecoder.decode(var7.substring(var8 + 1), StandardCharsets.UTF_8).trim();
                        if (isValidYoutubeVideoId(var10)) {
                           return var10;
                        }
                     }
                  }
               }
            }

            String var12 = var0.toLowerCase(Locale.ROOT);
            int var13 = var12.indexOf("youtu.be/");
            if (var13 >= 0) {
               String var14 = extractPathSegment(var0.substring(var13 + "youtu.be/".length()));
               if (isValidYoutubeVideoId(var14)) {
                  return var14;
               }
            }

            for (String var18 : new String[]{"/shorts/", "/live/", "/embed/"}) {
               int var19 = var12.indexOf(var18);
               if (var19 >= 0) {
                  String var20 = extractPathSegment(var0.substring(var19 + var18.length()));
                  if (isValidYoutubeVideoId(var20)) {
                     return var20;
                  }
               }
            }
         } catch (Throwable var11) {
         }

         return "";
      } else {
         return "";
      }
   }

   private static String extractPathSegment(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         int var1 = var0.length();

         for (char var5 : new char[]{'?', '#', '/', '&'}) {
            int var6 = var0.indexOf(var5);
            if (var6 >= 0 && var6 < var1) {
               var1 = var6;
            }
         }

         return var0.substring(0, var1).trim();
      } else {
         return "";
      }
   }

   public static long clampMaxDurationSec(int var0) {
      return var0 <= 0 ? 0L : Math.max(30L, Math.min(7200L, var0));
   }

   public static long clampMinDonationIdr(long var0) {
      return Math.max(0L, Math.min(10000000L, var0));
   }

   public static int clampVoteSkipThreshold(int var0) {
      return var0 <= 0 ? 0 : Math.max(2, Math.min(25, var0));
   }

   public static boolean isDurationAllowed(long var0, PlatformRoleKind var2, boolean var3, int var4, int var5) {
      if (var2 == PlatformRoleKind.HOST || var2 == PlatformRoleKind.MOD) {
         return true;
      } else if (var0 <= 0L) {
         return true;
      } else {
         long var6 = var3 ? Math.max(clampMaxDurationSec(var4), clampMaxDurationSec(var5)) : clampMaxDurationSec(var4);
         if (var5 <= 0 && var3 && var4 > 0) {
            return true;
         } else {
            return var6 <= 0L ? true : var0 <= var6 * 1000L;
         }
      }
   }

   public static long estimateDonationIdr(StreamEventBus.Platform var0, double var1, String var3, int var4) {
      if (var1 <= 0.0) {
         return 0L;
      }

      String var5 = var3 == null ? "" : var3.trim().toUpperCase(Locale.ROOT);
      if (var5.contains("COIN") || var0 == StreamEventBus.Platform.TIKTOK) {
         if ("IDR".equals(var5) || "RP".equals(var5)) {
            return Math.max(0L, Math.round(var1));
         }

         if (var5.contains("COIN") || var1 < 500.0) {
            int var6 = Math.max(50, var4 > 0 ? var4 : 250);
            return Math.max(0L, Math.round(var1 * var6));
         }
      }

      return !"USD".equals(var5) && !"$".equals(var5) ? Math.max(0L, Math.round(var1)) : Math.max(0L, Math.round(var1 * 16000.0));
   }

   public static boolean meetsMinDonation(PlatformRoleKind var0, long var1, long var3, long var5) {
      if (var0 != PlatformRoleKind.HOST && var0 != PlatformRoleKind.MOD) {
         long var7 = clampMinDonationIdr(var5);
         return var7 <= 0L ? var0 == PlatformRoleKind.DONOR || var1 > 0L || var3 > 0L : var1 >= var7 || var3 >= var7;
      } else {
         return true;
      }
   }

   /** Shared ordering policy; adapters may retain their own track objects. */
   public static <T> int insertionIndex(List<T> entries, T incoming, boolean priority, long minimum,
                                        java.util.function.ToDoubleFunction<T> amount,
                                        java.util.function.Predicate<T> donor) {
      if (entries == null || entries.isEmpty() || incoming == null || !priority)
         return entries == null ? 0 : entries.size();
      double value = amount.applyAsDouble(incoming);
      if (!(donor.test(incoming) || value > 0) || (minimum > 0 && value < minimum))
         return entries.size();
      for (int i = 0; i < entries.size(); i++) {
         T entry = entries.get(i);
         if (entry == null) continue;
         double previous = amount.applyAsDouble(entry);
         boolean eligible = (donor.test(entry) || previous > 0) && (minimum <= 0 || previous >= minimum);
         if (!eligible || value > previous + 1.0E-4) return i;
      }
      return entries.size();
   }

   public static int computeQueueInsertionIndex(List<QueueEntry> entries, QueueEntry incoming, boolean priority, long minimum) {
      return insertionIndex(entries, incoming, priority, minimum, QueueEntry::donationAmount,
            e -> e.role() == PlatformRoleKind.DONOR);
   }
}
