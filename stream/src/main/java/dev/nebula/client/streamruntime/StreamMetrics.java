package dev.nebula.client.streamruntime;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

public final class StreamMetrics {
   private final AtomicLong youtubeViewers = new AtomicLong(0L);
   private final AtomicLong tiktokViewers = new AtomicLong(0L);
   private final AtomicLong totalViewers = new AtomicLong(0L);
   private final AtomicLong youtubeLikes = new AtomicLong(0L);
   private final AtomicLong tiktokLikes = new AtomicLong(0L);
   private final AtomicLong totalLikes = new AtomicLong(0L);
   private final AtomicLong totalGiftCoins = new AtomicLong(0L);
   private final AtomicLong totalDonationIdr = new AtomicLong(0L);
   private final AtomicLong totalChatMessages = new AtomicLong(0L);
   private final AtomicLong lastDonationAtMs = new AtomicLong(0L);
   private volatile long cachedViewerKey = Long.MIN_VALUE;
   private volatile String cachedViewerText = "0";
   private volatile long cachedLikeKey = Long.MIN_VALUE;
   private volatile String cachedLikeText = "0";
   private volatile long cachedCoinKey = Long.MIN_VALUE;
   private volatile String cachedCoinText = "0";
   private volatile long cachedDonationKey = Long.MIN_VALUE;
   private volatile String cachedDonationText = "Rp 0";

   public synchronized void setYouTubeViewers(long var1) {
      long var3 = Math.max(0L, var1);
      this.youtubeViewers.set(var3);
      this.recomputeViewers();
   }

   public synchronized void setTikTokViewers(long var1) {
      long var3 = Math.max(0L, var1);
      this.tiktokViewers.set(var3);
      this.recomputeViewers();
   }

   public synchronized void setYouTubeLikes(long var1) {
      long var3 = Math.max(0L, var1);
      this.youtubeLikes.set(var3);
      this.recomputeLikes();
   }

   public synchronized void setTikTokTotalLikes(long var1) {
      long var3 = Math.max(0L, var1);
      this.tiktokLikes.accumulateAndGet(var3, Math::max);
      this.recomputeLikes();
   }

   public synchronized void addTikTokLikeDelta(long var1) {
      if (var1 > 0L) {
         this.tiktokLikes.addAndGet(var1);
         this.recomputeLikes();
      }
   }

   public synchronized void addGiftCoins(long var1) {
      if (var1 > 0L) {
         long var3 = this.totalGiftCoins.addAndGet(var1);
         if (var3 != this.cachedCoinKey) {
            this.cachedCoinText = formatCompact(var3);
            this.cachedCoinKey = var3;
         }
      }
   }

   public synchronized void addDonationIdr(long var1) {
      if (var1 > 0L) {
         this.lastDonationAtMs.set(System.currentTimeMillis());
         long var3 = this.totalDonationIdr.addAndGet(var1);
         if (var3 != this.cachedDonationKey) {
            this.cachedDonationText = formatRupiah(var3);
            this.cachedDonationKey = var3;
         }
      }
   }

   public void incrementChatCount() {
      this.totalChatMessages.incrementAndGet();
   }

   private void recomputeViewers() {
      long var1 = this.youtubeViewers.get() + this.tiktokViewers.get();
      this.totalViewers.set(var1);
      if (var1 != this.cachedViewerKey) {
         this.cachedViewerText = formatCompact(var1);
         this.cachedViewerKey = var1;
      }
   }

   private void recomputeLikes() {
      long var1 = this.youtubeLikes.get() + this.tiktokLikes.get();
      this.totalLikes.set(var1);
      if (var1 != this.cachedLikeKey) {
         this.cachedLikeText = formatCompact(var1);
         this.cachedLikeKey = var1;
      }
   }

   public String viewerText() {
      return this.cachedViewerText;
   }

   public String likeText() {
      return this.cachedLikeText;
   }

   public String giftCoinsText() {
      return this.cachedCoinText;
   }

   public String donationIdrText() {
      return this.cachedDonationText;
   }

   public long viewerCount() {
      return this.totalViewers.get();
   }

   public long likeCount() {
      return this.totalLikes.get();
   }

   public long youtubeViewerCount() {
      return this.youtubeViewers.get();
   }

   public long tiktokViewerCount() {
      return this.tiktokViewers.get();
   }

   public long youtubeLikeCount() {
      return this.youtubeLikes.get();
   }

   public long tiktokLikeCount() {
      return this.tiktokLikes.get();
   }

   public long giftCoinsTotal() {
      return this.totalGiftCoins.get();
   }

   public long donationIdrTotal() {
      return this.totalDonationIdr.get();
   }

   public long chatMessagesTotal() {
      return this.totalChatMessages.get();
   }

   public long lastDonationAtMs() {
      return this.lastDonationAtMs.get();
   }

   public synchronized void resetPlatform(StreamEventBus.Platform var1) {
      if (var1 == StreamEventBus.Platform.YOUTUBE) {
         this.youtubeViewers.set(0L);
         this.youtubeLikes.set(0L);
         this.recomputeViewers();
         this.recomputeLikes();
      } else if (var1 == StreamEventBus.Platform.TIKTOK) {
         this.tiktokViewers.set(0L);
         this.tiktokLikes.set(0L);
         this.recomputeViewers();
         this.recomputeLikes();
      }
   }

   public synchronized void resetAll() {
      this.youtubeViewers.set(0L);
      this.tiktokViewers.set(0L);
      this.totalViewers.set(0L);
      this.youtubeLikes.set(0L);
      this.tiktokLikes.set(0L);
      this.totalLikes.set(0L);
      this.totalGiftCoins.set(0L);
      this.totalDonationIdr.set(0L);
      this.totalChatMessages.set(0L);
      this.lastDonationAtMs.set(0L);
      this.cachedViewerKey = 0L;
      this.cachedViewerText = "0";
      this.cachedLikeKey = 0L;
      this.cachedLikeText = "0";
      this.cachedCoinKey = 0L;
      this.cachedCoinText = "0";
      this.cachedDonationKey = 0L;
      this.cachedDonationText = "Rp 0";
   }

   public static String formatCompact(long var0) {
      if (var0 <= 0L) {
         return "0";
      } else if (var0 < 1000L) {
         return Long.toString(var0);
      } else if (var0 < 1000000L) {
         double var5 = var0 / 1000.0;
         String var6 = var5 >= 100.0 ? String.format(Locale.US, "%.0fK", var5) : String.format(Locale.US, "%.1fK", var5);
         return var6.endsWith(".0K") ? var6.substring(0, var6.length() - 3) + "K" : var6;
      } else {
         double var2 = var0 / 1000000.0;
         String var4 = var2 >= 100.0 ? String.format(Locale.US, "%.0fM", var2) : String.format(Locale.US, "%.1fM", var2);
         return var4.endsWith(".0M") ? var4.substring(0, var4.length() - 3) + "M" : var4;
      }
   }

   public static String formatRupiah(long var0) {
      if (var0 <= 0L) {
         return "Rp 0";
      }

      String var2 = Long.toString(var0);
      StringBuilder var3 = new StringBuilder(var2.length() + 6);
      var3.append("Rp ");
      int var4 = var2.length();

      for (int var5 = 0; var5 < var4; var5++) {
         var3.append(var2.charAt(var5));
         int var6 = var4 - 1 - var5;
         if (var6 > 0 && var6 % 3 == 0) {
            var3.append('.');
         }
      }

      return var3.toString();
   }
}
