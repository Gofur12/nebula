package dev.nebulamusicmusic.streambridge.request;

import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public final class StreamRequestRules {
   private StreamRequestRules() {
   }

   private static dev.nebula.client.streamruntime.PlatformRoleKind role(PlatformRoleKind role) {
      return role == null ? dev.nebula.client.streamruntime.PlatformRoleKind.VIEWER
         : dev.nebula.client.streamruntime.PlatformRoleKind.valueOf(role.name());
   }

   public static boolean isValidYoutubeVideoId(String value) {
      return dev.nebula.client.streamruntime.StreamRequestRules.isValidYoutubeVideoId(value);
   }

   public static String extractYoutubeVideoIdFromQuery(String value) {
      return dev.nebula.client.streamruntime.StreamRequestRules.extractYoutubeVideoIdFromQuery(value);
   }

   public static long clampMaxDurationSec(int value) {
      return dev.nebula.client.streamruntime.StreamRequestRules.clampMaxDurationSec(value);
   }

   public static long clampMinDonationIdr(long value) {
      return dev.nebula.client.streamruntime.StreamRequestRules.clampMinDonationIdr(value);
   }

   public static int clampVoteSkipThreshold(int value) {
      return dev.nebula.client.streamruntime.StreamRequestRules.clampVoteSkipThreshold(value);
   }

   public static boolean isDurationAllowed(long duration, PlatformRoleKind role, boolean donor, int normal, int priority) {
      return dev.nebula.client.streamruntime.StreamRequestRules.isDurationAllowed(duration, role(role), donor, normal, priority);
   }

   public static long estimateDonationIdr(StreamPlatform platform, double amount, String currency, int rate) {
      var nativePlatform = platform == null ? dev.nebula.client.streamruntime.StreamEventBus.Platform.SYSTEM
         : dev.nebula.client.streamruntime.StreamEventBus.Platform.valueOf(platform.name());
      return dev.nebula.client.streamruntime.StreamRequestRules.estimateDonationIdr(nativePlatform, amount, currency, rate);
   }

   public static boolean meetsMinDonation(PlatformRoleKind role, long amount, long known, long minimum) {
      return dev.nebula.client.streamruntime.StreamRequestRules.meetsMinDonation(role(role), amount, known, minimum);
   }

   public static int computeQueueInsertionIndex(List<QueuedSongRequest> var0, QueuedSongRequest var1, boolean var2, long var3) {
      if (var0 != null && !var0.isEmpty() && var1 != null && var2) {
         double var5 = var1.donationAmount;
         boolean var7 = (var1.role == PlatformRoleKind.DONOR || var5 > 0.0) && (var3 <= 0L || var5 >= var3);
         if (!var7) {
            return var0.size();
         }

         for (int var8 = 0; var8 < var0.size(); var8++) {
            QueuedSongRequest var9 = (QueuedSongRequest)var0.get(var8);
            if (var9 != null) {
               double var10 = var9.donationAmount;
               boolean var12 = (var9.role == PlatformRoleKind.DONOR || var10 > 0.0) && (var3 <= 0L || var10 >= var3);
               if (!var12) {
                  return var8;
               }

               if (var5 > var10 + 1.0E-4) {
                  return var8;
               }
            }
         }

         return var0.size();
      } else {
         return var0 == null ? 0 : var0.size();
      }
   }
}
