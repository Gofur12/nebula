package Dev.lyricszymu.streambridge.pipeline;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.streambridge.filtering.BanwordManager;
import Dev.lyricszymu.streambridge.filtering.BlockedUsernameManager;
import Dev.lyricszymu.streambridge.request.StreamHudFeedbackEvent;
import Dev.lyricszymu.streambridge.request.StreamRequestManager;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class ChatMessagePipeline {
   public static final int DEFAULT_CHAT_QUEUE_CAPACITY = 160;
   public static final int DEFAULT_ALERT_QUEUE_CAPACITY = 48;
   public static final int DEFAULT_FEEDBACK_QUEUE_CAPACITY = 32;
   private static final int DEDUP_CACHE_LIMIT = 256;
   private final MessageQueue<IncomingChatMessage> chatQueue;
   private final MessageQueue<StreamAlertEvent> alertQueue;
   private final MessageQueue<StreamHudFeedbackEvent> feedbackQueue;
   private final StreamLiveMetrics metrics;
   private final BanwordManager banwords;
   private final BlockedUsernameManager blockedUsers;
   private final List<Consumer<IncomingChatMessage>> chatListeners = new CopyOnWriteArrayList<>();
   private final List<Consumer<StreamAlertEvent>> alertListeners = new CopyOnWriteArrayList<>();
   private final List<Consumer<StreamHudFeedbackEvent>> feedbackListeners = new CopyOnWriteArrayList<>();
   private final Map<String, Boolean> recentIds = new LinkedHashMap<String, Boolean>(272, 0.75F, false) {
      @Override
      protected boolean removeEldestEntry(Entry<String, Boolean> var1) {
         return this.size() > 256;
      }
   };
   private volatile StreamRequestManager requestManager;
   private volatile ExecutorService worker;
   private volatile boolean active = true;

   public ChatMessagePipeline(BanwordManager var1, BlockedUsernameManager var2) {
      this.chatQueue = new MessageQueue<>(160);
      this.alertQueue = new MessageQueue<>(48);
      this.feedbackQueue = new MessageQueue<>(32);
      this.metrics = new StreamLiveMetrics();
      this.banwords = var1;
      this.blockedUsers = var2;
      this.ensureWorker();
   }

   public void attachRequestManager(StreamRequestManager var1) {
      this.requestManager = var1;
   }

   private synchronized void ensureWorker() {
      if (this.worker == null || this.worker.isShutdown()) {
         this.active = true;
         this.worker = Executors.newSingleThreadExecutor(var0 -> {
            Thread var1 = new Thread(var0, "LyricsZymu-StreamPipeline");
            var1.setDaemon(true);
            return var1;
         });
      }
   }

   public void submitChat(IncomingChatMessage var1) {
      if (var1 != null && this.active) {
         this.ensureWorker();
         ExecutorService var2 = this.worker;
         if (var2 != null && !var2.isShutdown()) {
            var2.execute(() -> this.processChatInternal(var1));
         }
      }
   }

   public void submitAlert(StreamAlertEvent var1) {
      if (var1 != null && this.active) {
         this.ensureWorker();
         ExecutorService var2 = this.worker;
         if (var2 != null && !var2.isShutdown()) {
            var2.execute(() -> this.processAlertInternal(var1));
         }
      }
   }

   public void submitFeedback(StreamHudFeedbackEvent var1) {
      if (var1 != null && this.active) {
         this.feedbackQueue.offer(var1);

         for (Consumer var3 : this.feedbackListeners) {
            try {
               var3.accept(var1);
            } catch (Throwable var5) {
               LyricsZymu.LOG.warn("[StreamBridge] Feedback listener error", var5);
            }
         }
      }
   }

   private void processChatInternal(IncomingChatMessage var1) {
      try {
         if (!var1.id.isEmpty()) {
            synchronized (this.recentIds) {
               if (this.recentIds.containsKey(var1.id)) {
                  return;
               }

               this.recentIds.put(var1.id, Boolean.TRUE);
            }
         }

         if (this.blockedUsers != null && this.blockedUsers.isBlocked(var1.username, var1.displayName)) {
            return;
         }

         IncomingChatMessage var10 = var1;
         if (this.banwords != null) {
            BanwordManager.FilterResult var3 = this.banwords.filterMessage(var1.rawMessage);
            if (var3.blocked) {
               return;
            }

            if (var3.modified) {
               var10 = var1.withFilteredMessage(var3.filteredText);
            }
         }

         this.metrics.incrementChatCount();
         this.chatQueue.offer(var10);
         StreamRequestManager var11 = this.requestManager;
         if (var11 != null) {
            String var4 = var10.badgeLabel != null ? var10.badgeLabel.toUpperCase(Locale.ROOT) : "";
            if (var10.role == PlatformRoleKind.SUB
               || var10.role == PlatformRoleKind.VIP
               || var4.contains("JOIN")
               || var4.contains("FOLLOW")
               || var4.contains("MEMBER")
               || var4.contains("SUB")) {
               var11.recordFollower(var10.platform, var10.username, var10.displayName);
            }

            if (var10.isDonationOrPaid() || var4.contains("GIFT") || var4.contains("DONOR") || var4.contains("SUPER")) {
               var11.recordGifter(var10.platform, var10.username, var10.displayName);
            }

            var11.handleFilteredMessage(var10);
         }

         for (Consumer var5 : this.chatListeners) {
            try {
               var5.accept(var10);
            } catch (Throwable var7) {
               LyricsZymu.LOG.warn("[StreamBridge] Chat listener error", var7);
            }
         }
      } catch (Throwable var9) {
         LyricsZymu.LOG.warn("[StreamBridge] Pipeline chat processing failed", var9);
      }
   }

   private void processAlertInternal(StreamAlertEvent var1) {
      try {
         if (!var1.id.isEmpty()) {
            String var2 = "ALERT:" + var1.id;
            synchronized (this.recentIds) {
               if (this.recentIds.containsKey(var2)) {
                  return;
               }

               this.recentIds.put(var2, Boolean.TRUE);
            }
         }

         if (this.blockedUsers != null && this.blockedUsers.isBlocked(var1.senderName, var1.senderName)) {
            return;
         }

         StreamAlertEvent var10 = var1;
         if (this.banwords != null && !var1.message.isEmpty()) {
            BanwordManager.FilterResult var11 = this.banwords.filterMessage(var1.message);
            if (var11.blocked) {
               var10 = new StreamAlertEvent(
                  var1.id,
                  var1.kind,
                  var1.platform,
                  var1.senderName,
                  var1.amountFormatted,
                  var1.amountNumeric,
                  var1.currency,
                  var1.giftName,
                  var1.giftCount,
                  "",
                  var1.timestampMs
               );
            } else if (var11.modified) {
               var10 = new StreamAlertEvent(
                  var1.id,
                  var1.kind,
                  var1.platform,
                  var1.senderName,
                  var1.amountFormatted,
                  var1.amountNumeric,
                  var1.currency,
                  var1.giftName,
                  var1.giftCount,
                  var11.filteredText,
                  var1.timestampMs
               );
            }
         }

         StreamRequestManager var12 = this.requestManager;
         if (var12 != null) {
            if (var10.kind == StreamAlertEvent.AlertKind.MEMBERSHIP) {
               var12.recordFollower(var10.platform, var10.senderName, var10.senderName);
            } else {
               var12.recordGifter(var10.platform, var10.senderName, var10.senderName);
            }
         }

         this.alertQueue.offer(var10);

         for (Consumer var5 : this.alertListeners) {
            try {
               var5.accept(var10);
            } catch (Throwable var7) {
               LyricsZymu.LOG.warn("[StreamBridge] Alert listener error", var7);
            }
         }
      } catch (Throwable var9) {
         LyricsZymu.LOG.warn("[StreamBridge] Pipeline alert processing failed", var9);
      }
   }

   public int drainChats(List<? super IncomingChatMessage> var1, int var2) {
      return this.chatQueue.drainTo(var1, var2);
   }

   public int drainAlerts(List<? super StreamAlertEvent> var1, int var2) {
      return this.alertQueue.drainTo(var1, var2);
   }

   public int drainFeedback(List<? super StreamHudFeedbackEvent> var1, int var2) {
      return this.feedbackQueue.drainTo(var1, var2);
   }

   public int drainAllChats(List<? super IncomingChatMessage> var1) {
      return this.chatQueue.drainAll(var1);
   }

   public int drainAllAlerts(List<? super StreamAlertEvent> var1) {
      return this.alertQueue.drainAll(var1);
   }

   public int drainAllFeedback(List<? super StreamHudFeedbackEvent> var1) {
      return this.feedbackQueue.drainAll(var1);
   }

   public int snapshotLatestChats(List<? super IncomingChatMessage> var1, int var2) {
      return this.chatQueue.snapshotLatest(var1, var2);
   }

   public int snapshotLatestAlerts(List<? super StreamAlertEvent> var1, int var2) {
      return this.alertQueue.snapshotLatest(var1, var2);
   }

   public int snapshotLatestFeedback(List<? super StreamHudFeedbackEvent> var1, int var2) {
      return this.feedbackQueue.snapshotLatest(var1, var2);
   }

   public IncomingChatMessage pollChat() {
      return this.chatQueue.poll();
   }

   public StreamAlertEvent pollAlert() {
      return this.alertQueue.poll();
   }

   public StreamHudFeedbackEvent pollFeedback() {
      return this.feedbackQueue.poll();
   }

   public StreamLiveMetrics metrics() {
      return this.metrics;
   }

   public BanwordManager banwords() {
      return this.banwords;
   }

   public BlockedUsernameManager blockedUsers() {
      return this.blockedUsers;
   }

   public void addChatListener(Consumer<IncomingChatMessage> var1) {
      if (var1 != null) {
         this.chatListeners.add(var1);
      }
   }

   public void removeChatListener(Consumer<IncomingChatMessage> var1) {
      if (var1 != null) {
         this.chatListeners.remove(var1);
      }
   }

   public void addAlertListener(Consumer<StreamAlertEvent> var1) {
      if (var1 != null) {
         this.alertListeners.add(var1);
      }
   }

   public void removeAlertListener(Consumer<StreamAlertEvent> var1) {
      if (var1 != null) {
         this.alertListeners.remove(var1);
      }
   }

   public void addFeedbackListener(Consumer<StreamHudFeedbackEvent> var1) {
      if (var1 != null) {
         this.feedbackListeners.add(var1);
      }
   }

   public void removeFeedbackListener(Consumer<StreamHudFeedbackEvent> var1) {
      if (var1 != null) {
         this.feedbackListeners.remove(var1);
      }
   }

   public void clearQueues() {
      this.chatQueue.clear();
      this.alertQueue.clear();
      this.feedbackQueue.clear();
      synchronized (this.recentIds) {
         this.recentIds.clear();
      }
   }

   public synchronized void shutdown() {
      this.active = false;
      this.clearQueues();
      if (this.worker != null) {
         this.worker.shutdownNow();
         this.worker = null;
      }
   }
}
