package dev.nebulamusicmusic.streambridge;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.streambridge.pipeline.ChatMessagePipeline;
import dev.nebulamusicmusic.streambridge.pipeline.StreamAlertEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamLiveMetrics;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

public final class LiveTimerManager {
   private static final long MAX_REMAINING_MS = 359999000L;
   private static final long PERIODIC_SAVE_MS = 5000L;
   private static final int DEDUP_LIMIT = 256;
   private static volatile LiveTimerManager instance;
   private final Object lock = new Object();
   private final Map<String, Boolean> processedAlertIds = new LinkedHashMap<String, Boolean>(272, 0.75F, false) {
      @Override
      protected boolean removeEldestEntry(Entry<String, Boolean> var1) {
         return this.size() > 256;
      }
   };
   private final Consumer<StreamAlertEvent> alertListener = this::handleIncomingAlert;
   private ChatMessagePipeline attachedPipeline;
   private boolean initializedFromConfig;
   private long remainingMs = 1800000L;
   private boolean running = false;
   private long lastTickMs = 0L;
   private long lastPersistMs = 0L;
   private int lastDeltaSec = 0;
   private long lastNominalIdr = 0L;
   private String lastDonorName = "";
   private String lastSourceLabel = "";
   private long lastFeedbackAtMs = 0L;
   private boolean lastNegative = false;

   private LiveTimerManager() {
      this.syncFromConfig();
   }

   public static LiveTimerManager get() {
      LiveTimerManager var0 = instance;
      if (var0 == null) {
         synchronized (LiveTimerManager.class) {
            var0 = instance;
            if (var0 == null) {
               var0 = new LiveTimerManager();
               instance = var0;
            }
         }
      }

      return var0;
   }

   public void attachPipeline(ChatMessagePipeline var1) {
      if (var1 != null) {
         synchronized (this.lock) {
            if (this.attachedPipeline != var1) {
               if (this.attachedPipeline != null) {
                  try {
                     this.attachedPipeline.removeAlertListener(this.alertListener);
                  } catch (Throwable var5) {
                  }
               }

               this.attachedPipeline = var1;
               var1.addAlertListener(this.alertListener);
            }
         }
      }
   }

   public void detachPipeline() {
      synchronized (this.lock) {
         if (this.attachedPipeline != null) {
            try {
               this.attachedPipeline.removeAlertListener(this.alertListener);
            } catch (Throwable var4) {
            }

            this.attachedPipeline = null;
         }
      }
   }

   public void syncFromConfig() {
      NebulaConfig var1 = ConfigManager.get();
      if (var1 != null) {
         synchronized (this.lock) {
            if (!this.initializedFromConfig) {
               long var3 = var1.streamTimerRemainingMs;
               if (var3 < 0L) {
                  var3 = Math.max(60, var1.streamTimerInitialSec) * 1000L;
               }

               this.remainingMs = Math.max(0L, Math.min(359999000L, var3));
               this.running = var1.streamTimerRunning && this.remainingMs > 0L;
               this.lastTickMs = System.currentTimeMillis();
               this.initializedFromConfig = true;
            }
         }
      }
   }

   public void tick() {
      long var1 = System.currentTimeMillis();
      boolean var3 = false;
      synchronized (this.lock) {
         if (!this.initializedFromConfig) {
            this.syncFromConfig();
         }

         if (!this.running) {
            this.lastTickMs = var1;
            return;
         }

         if (!StreamBridgeManager.get().isActivated()) {
            this.lastTickMs = var1;
            return;
         }

         if (this.lastTickMs <= 0L) {
            this.lastTickMs = var1;
            return;
         }

         long var5 = var1 - this.lastTickMs;
         this.lastTickMs = var1;
         if (var5 <= 0L) {
            return;
         }

         if (var5 > 5000L) {
            var5 = 5000L;
         }

         if (this.remainingMs > 0L) {
            this.remainingMs = Math.max(0L, this.remainingMs - var5);
            if (this.remainingMs == 0L) {
               this.running = false;
               var3 = true;
            } else if (var1 - this.lastPersistMs >= 5000L) {
               var3 = true;
            }

            this.writeStateToConfigLocked();
         } else {
            this.running = false;
            this.writeStateToConfigLocked();
            var3 = true;
         }
      }

      if (var3) {
         this.lastPersistMs = var1;
         ConfigManager.save();
      }
   }

   private void handleIncomingAlert(StreamAlertEvent var1) {
      if (var1 != null) {
         try {
            if (!StreamBridgeManager.get().isActivated()) {
               return;
            }

            NebulaConfig var2 = ConfigManager.get();
            if (var2 == null || !var2.streamTimerEnabled) {
               return;
            }

            if (var1.id != null && !var1.id.isEmpty()) {
               synchronized (this.processedAlertIds) {
                  if (this.processedAlertIds.containsKey(var1.id)) {
                     return;
                  }

                  this.processedAlertIds.put(var1.id, Boolean.TRUE);
               }
            }

            long var9 = resolveNominalIdr(var1, var2);
            if (var9 <= 0L) {
               return;
            }

            String var5 = var1.senderName != null && !var1.senderName.isBlank() ? var1.senderName.trim() : "Donatur";
            String var6 = var1.kind != null ? var1.kind.label : "Donasi";
            this.applyDonationIdr(var9, var5, var6);
         } catch (Throwable var8) {
            Nebula.LOG.warn("[LiveTimer] Failed handling donation alert", var8);
         }
      }
   }

   private static long resolveNominalIdr(StreamAlertEvent var0, NebulaConfig var1) {
      if (var0 == null) {
         return 0L;
      }

      String var2 = var0.currency == null ? "" : var0.currency.trim().toUpperCase(Locale.ROOT);
      int var3 = var1 != null ? Math.max(50, var1.streamTimerCoinRateIdr) : 250;
      if (var0.kind != StreamAlertEvent.AlertKind.TIKTOK_GIFT && !var2.contains("COIN")) {
         if (!(var0.amountNumeric > 0.0)) {
            String var8 = var0.amountFormatted == null ? "" : var0.amountFormatted;
            if (!var8.isEmpty()) {
               String var5 = var8.replaceAll("[^0-9]", "");
               if (!var5.isEmpty()) {
                  try {
                     return Long.parseLong(var5);
                  } catch (NumberFormatException var7) {
                  }
               }
            }

            return 0L;
         } else {
            return !"USD".equals(var2) && !"$".equals(var2) ? Math.round(var0.amountNumeric) : Math.round(var0.amountNumeric * 16000.0);
         }
      } else {
         double var4 = var0.amountNumeric > 0.0 ? var0.amountNumeric : Math.max(1, var0.giftCount);
         return Math.max(0L, Math.round(var4 * var3));
      }
   }

   public int computeAddedSeconds(long var1, NebulaConfig var3) {
      if (var1 > 0L && var3 != null) {
         List var4 = var3.streamTimerTiers;
         if (var4 != null) {
            for (NebulaConfig.DonationTimeRule var6 : (Iterable<NebulaConfig.DonationTimeRule>)(Iterable<?>)var4) {
               if (var6 != null && var6.amountIdr == var1 && var6.addSeconds > 0) {
                  return var6.addSeconds;
               }
            }
         }

         if (var3.streamTimerAutoMultiple && var3.streamTimerPer1kSec > 0) {
            double var8 = var1 / 1000.0;
            int var7 = (int)Math.round(var8 * var3.streamTimerPer1kSec);
            if (var7 <= 0 && var1 >= 500L) {
               var7 = 1;
            }

            return Math.max(0, Math.min(86400, var7));
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public int applyDonationIdr(long var1, String var3, String var4) {
      NebulaConfig var5 = ConfigManager.get();
      if (var5 == null) {
         return 0;
      }

      int var6 = this.computeAddedSeconds(var1, var5);
      if (var6 <= 0) {
         return 0;
      }

      long var7 = System.currentTimeMillis();
      synchronized (this.lock) {
         long var10 = var6 * 1000L;
         this.remainingMs = Math.max(0L, Math.min(359999000L, this.remainingMs + var10));
         this.lastDeltaSec = var6;
         this.lastNominalIdr = var1;
         this.lastDonorName = var3 != null && !var3.isBlank() ? var3.trim() : "Donatur";
         this.lastSourceLabel = var4 == null ? "" : var4;
         this.lastFeedbackAtMs = var7;
         this.lastNegative = false;
         this.lastTickMs = var7;
         this.writeStateToConfigLocked();
      }

      this.lastPersistMs = var7;
      ConfigManager.save();
      return var6;
   }

   public int simulateTestDonation(long var1, String var3) {
      return this.applyDonationIdr(Math.max(1000L, var1), var3, "Tes Donasi");
   }

   public void start() {
      if (StreamBridgeManager.get().isActivated()) {
         long var1 = System.currentTimeMillis();
         synchronized (this.lock) {
            if (this.remainingMs <= 0L) {
               NebulaConfig var4 = ConfigManager.get();
               int var5 = var4 != null ? Math.max(60, var4.streamTimerInitialSec) : 1800;
               this.remainingMs = var5 * 1000L;
            }

            this.running = true;
            this.lastTickMs = var1;
            this.writeStateToConfigLocked();
         }

         this.lastPersistMs = var1;
         ConfigManager.save();
      }
   }

   public void pause() {
      long var1 = System.currentTimeMillis();
      synchronized (this.lock) {
         this.running = false;
         this.lastTickMs = var1;
         this.writeStateToConfigLocked();
      }

      this.lastPersistMs = var1;
      ConfigManager.save();
   }

   public boolean toggleRunning() {
      boolean var1;
      synchronized (this.lock) {
         var1 = this.running;
      }

      if (var1) {
         this.pause();
         return false;
      } else {
         this.start();
         return true;
      }
   }

   public void reset() {
      long var1 = System.currentTimeMillis();
      NebulaConfig var3 = ConfigManager.get();
      int var4 = var3 != null ? Math.max(60, var3.streamTimerInitialSec) : 1800;
      synchronized (this.lock) {
         this.running = false;
         this.remainingMs = Math.max(0L, Math.min(359999000L, var4 * 1000L));
         this.lastTickMs = var1;
         this.lastFeedbackAtMs = 0L;
         this.writeStateToConfigLocked();
      }

      this.lastPersistMs = var1;
      ConfigManager.save();
   }

   public void setInitialDurationSec(int var1, boolean var2) {
      int var3 = Math.max(60, Math.min(864000, var1));
      long var4 = System.currentTimeMillis();
      NebulaConfig var6 = ConfigManager.get();
      synchronized (this.lock) {
         if (var6 != null) {
            var6.streamTimerInitialSec = var3;
         }

         if (var2) {
            this.remainingMs = Math.min(359999000L, var3 * 1000L);
            this.lastTickMs = var4;
         }

         this.writeStateToConfigLocked();
      }

      this.lastPersistMs = var4;
      ConfigManager.save();
   }

   public void addManualMinutes(int var1) {
      if (var1 != 0) {
         long var2 = System.currentTimeMillis();
         long var4 = var1 * 60000L;
         synchronized (this.lock) {
            long var7 = this.remainingMs;
            this.remainingMs = Math.max(0L, Math.min(359999000L, var7 + var4));
            if (this.remainingMs == 0L) {
               this.running = false;
            }

            this.lastDeltaSec = Math.abs(var1 * 60);
            this.lastNominalIdr = 0L;
            this.lastDonorName = "Koreksi Manual";
            this.lastSourceLabel = "Manual";
            this.lastFeedbackAtMs = var2;
            this.lastNegative = var1 < 0;
            this.lastTickMs = var2;
            this.writeStateToConfigLocked();
         }

         this.lastPersistMs = var2;
         ConfigManager.save();
      }
   }

   public boolean addOrUpdateTier(long var1, int var3) {
      if (var1 >= 100L && var3 > 0) {
         NebulaConfig var4 = ConfigManager.get();
         if (var4 == null) {
            return false;
         }

         synchronized (this.lock) {
            if (var4.streamTimerTiers == null) {
               var4.streamTimerTiers = new ArrayList<>();
            }

            boolean var6 = false;

            for (NebulaConfig.DonationTimeRule var8 : var4.streamTimerTiers) {
               if (var8 != null && var8.amountIdr == var1) {
                  var8.addSeconds = Math.max(1, Math.min(86400, var3));
                  var6 = true;
                  break;
               }
            }

            if (!var6) {
               var4.streamTimerTiers.add(new NebulaConfig.DonationTimeRule(var1, var3));
            }

            var4.streamTimerTiers.sort((var0, var1x) -> Long.compare(var0.amountIdr, var1x.amountIdr));
         }

         ConfigManager.save();
         return true;
      } else {
         return false;
      }
   }

   public void adjustTierSeconds(int var1, int var2) {
      NebulaConfig var3 = ConfigManager.get();
      if (var3 != null && var3.streamTimerTiers != null) {
         synchronized (this.lock) {
            if (var1 >= 0 && var1 < var3.streamTimerTiers.size()) {
               NebulaConfig.DonationTimeRule var5 = var3.streamTimerTiers.get(var1);
               if (var5 != null) {
                  var5.addSeconds = Math.max(5, Math.min(86400, var5.addSeconds + var2));
               }
            }
         }

         ConfigManager.save();
      }
   }

   public void removeTier(int var1) {
      NebulaConfig var2 = ConfigManager.get();
      if (var2 != null && var2.streamTimerTiers != null) {
         synchronized (this.lock) {
            if (var1 >= 0 && var1 < var2.streamTimerTiers.size()) {
               var2.streamTimerTiers.remove(var1);
            }
         }

         ConfigManager.save();
      }
   }

   public List<NebulaConfig.DonationTimeRule> tiersSnapshot() {
      NebulaConfig var1 = ConfigManager.get();
      if (var1 != null && var1.streamTimerTiers != null) {
         synchronized (this.lock) {
            return new ArrayList<>(var1.streamTimerTiers);
         }
      } else {
         return Collections.emptyList();
      }
   }

   public long remainingMs() {
      synchronized (this.lock) {
         return this.remainingMs;
      }
   }

   public boolean isRunning() {
      synchronized (this.lock) {
         return this.running;
      }
   }

   public LiveTimerManager.FeedbackSnapshot feedbackSnapshot(long var1) {
      synchronized (this.lock) {
         return this.lastFeedbackAtMs > 0L && var1 - this.lastFeedbackAtMs <= 4600L
            ? new LiveTimerManager.FeedbackSnapshot(this.lastDeltaSec, this.lastNominalIdr, this.lastDonorName, this.lastFeedbackAtMs, this.lastNegative)
            : null;
      }
   }

   public void shutdown() {
      synchronized (this.lock) {
         this.writeStateToConfigLocked();
      }

      this.detachPipeline();
      ConfigManager.save();
   }

   private void writeStateToConfigLocked() {
      NebulaConfig var1 = ConfigManager.get();
      if (var1 != null) {
         var1.streamTimerRemainingMs = this.remainingMs;
         var1.streamTimerRunning = this.running;
      }
   }

   public static String formatHms(long var0) {
      long var2 = Math.max(0L, (var0 + 999L) / 1000L);
      long var4 = var2 / 3600L;
      long var6 = var2 % 3600L / 60L;
      long var8 = var2 % 60L;
      return String.format(Locale.ROOT, "%02d:%02d:%02d", var4, var6, var8);
   }

   public static String formatMmSs(int var0) {
      int var1 = Math.abs(var0);
      int var2 = var1 / 60;
      int var3 = var1 % 60;
      return String.format(Locale.ROOT, "%02d:%02d", var2, var3);
   }

   public static String formatDurationShort(int var0) {
      if (var0 < 60) {
         return var0 + " dtk";
      } else {
         return var0 % 60 == 0 ? var0 / 60 + " mnt" : var0 / 60 + "m " + var0 % 60 + "d";
      }
   }

   public static String formatRupiah(long var0) {
      return StreamLiveMetrics.formatRupiah(var0);
   }

   public record FeedbackSnapshot(int deltaSec, long nominalIdr, String donorName, long createdAtMs, boolean negative) {
      public String formattedText() {
         String var1 = this.negative ? "-" : "+";
         String var2 = LiveTimerManager.formatMmSs(this.deltaSec);
         if (this.nominalIdr <= 0L) {
            return var1 + var2 + " • Manual";
         }

         String var3 = LiveTimerManager.formatRupiah(this.nominalIdr);
         String var4 = this.donorName != null && !this.donorName.isEmpty() ? " [" + this.donorName + "]" : "";
         return var1 + var2 + " • " + var3 + var4;
      }
   }
}
