package dev.nebulamusicmusic.streambridge.pipeline;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.streambridge.filtering.BanwordManager;
import dev.nebulamusicmusic.streambridge.filtering.BlockedUsernameManager;
import dev.nebulamusicmusic.streambridge.request.StreamHudFeedbackEvent;
import dev.nebulamusicmusic.streambridge.request.StreamRequestManager;
import dev.nebulamusicmusic.streambridge.request.StreamRequestRules;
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
   public static final int DEFAULT_FOLLOW_QUEUE_CAPACITY = 48;
   public static final int DEFAULT_LIKE_QUEUE_CAPACITY = 64;
   private static final int DEDUP_CACHE_LIMIT = 256;
   private final MessageQueue<IncomingChatMessage> chatQueue;
   private final MessageQueue<StreamAlertEvent> alertQueue;
   private final MessageQueue<StreamHudFeedbackEvent> feedbackQueue;
   private final MessageQueue<StreamFollowEvent> followQueue;
   private final MessageQueue<StreamFollowEvent> likeQueue;
   private final StreamLiveMetrics metrics;
   private final BanwordManager banwords;
   private final BlockedUsernameManager blockedUsers;
   private final List<Consumer<IncomingChatMessage>> chatListeners = new CopyOnWriteArrayList<>();
   private final List<Consumer<StreamAlertEvent>> alertListeners = new CopyOnWriteArrayList<>();
   private final List<Consumer<StreamHudFeedbackEvent>> feedbackListeners = new CopyOnWriteArrayList<>();
   private final List<Consumer<StreamFollowEvent>> followListeners = new CopyOnWriteArrayList<>();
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
      this.followQueue = new MessageQueue<>(48);
      this.likeQueue = new MessageQueue<>(64);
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
               Nebula.LOG.warn("[StreamBridge] Feedback listener error", var5);
            }
         }
      }
   }

   public void submitFollow(StreamFollowEvent var1) {
      if (var1 != null && this.active) {
         this.ensureWorker();
         ExecutorService var2 = this.worker;
         if (var2 != null && !var2.isShutdown()) {
            var2.execute(() -> this.processFollowInternal(var1));
         }
      }
   }

   private void processChatInternal(IncomingChatMessage var1) {
      try {
         if (var1 == null || var1.isLikeEvent()) {
            return;
         }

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

         IncomingChatMessage var12 = var1;
         if (this.banwords != null) {
            BanwordManager.FilterResult var3 = this.banwords.filterMessage(var1.rawMessage);
            if (var3.blocked) {
               return;
            }

            if (var3.modified) {
               var12 = var1.withFilteredMessage(var3.filteredText);
            }
         }

         this.metrics.incrementChatCount();
         this.chatQueue.offer(var12);
         StreamRequestManager var13 = this.requestManager;
         if (var13 != null) {
            String var4 = var12.badgeLabel != null ? var12.badgeLabel.toUpperCase(Locale.ROOT) : "";
            if (var12.role == PlatformRoleKind.SUB
               || var12.role == PlatformRoleKind.VIP
               || var4.contains("JOIN")
               || var4.contains("FOLLOW")
               || var4.contains("MEMBER")
               || var4.contains("SUB")) {
               var13.recordFollower(var12.platform, var12.username, var12.displayName);
            }

            if (var12.isDonationOrPaid() || var4.contains("GIFT") || var4.contains("DONOR") || var4.contains("SUPER")) {
               NebulaConfig var5 = ConfigManager.get();
               int var6 = var5 != null ? Math.max(50, var5.streamTimerCoinRateIdr) : 250;
               long var7 = StreamRequestRules.estimateDonationIdr(var12.platform, var12.amountNumeric, var12.currency, var6);
               var13.recordGifter(var12.platform, var12.username, var12.displayName, var7);
            }

            var13.handleFilteredMessage(var12);
         }

         for (Consumer var15 : this.chatListeners) {
            try {
               var15.accept(var12);
            } catch (Throwable var9) {
               Nebula.LOG.warn("[StreamBridge] Chat listener error", var9);
            }
         }
      } catch (Throwable var11) {
         Nebula.LOG.warn("[StreamBridge] Pipeline chat processing failed", var11);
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

         StreamAlertEvent var13 = var1;
         if (this.banwords != null && !var1.message.isEmpty()) {
            BanwordManager.FilterResult var14 = this.banwords.filterMessage(var1.message);
            if (var14.blocked) {
               var13 = new StreamAlertEvent(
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
            } else if (var14.modified) {
               var13 = new StreamAlertEvent(
                  var1.id,
                  var1.kind,
                  var1.platform,
                  var1.senderName,
                  var1.amountFormatted,
                  var1.amountNumeric,
                  var1.currency,
                  var1.giftName,
                  var1.giftCount,
                  var14.filteredText,
                  var1.timestampMs
               );
            }
         }

         StreamRequestManager var15 = this.requestManager;
         if (var15 != null) {
            if (var13.kind == StreamAlertEvent.AlertKind.MEMBERSHIP) {
               var15.recordFollower(var13.platform, var13.senderName, var13.senderName);
            } else {
               NebulaConfig var4 = ConfigManager.get();
               int var5 = var4 != null ? Math.max(50, var4.streamTimerCoinRateIdr) : 250;
               double var6 = var13.amountNumeric > 0.0 ? var13.amountNumeric : Math.max(0, var13.giftCount);
               long var8 = StreamRequestRules.estimateDonationIdr(var13.platform, var6, var13.currency, var5);
               var15.recordGifter(var13.platform, var13.senderName, var13.senderName, var8);
            }
         }

         this.alertQueue.offer(var13);

         for (Consumer var17 : this.alertListeners) {
            try {
               var17.accept(var13);
            } catch (Throwable var10) {
               Nebula.LOG.warn("[StreamBridge] Alert listener error", var10);
            }
         }
      } catch (Throwable var12) {
         Nebula.LOG.warn("[StreamBridge] Pipeline alert processing failed", var12);
      }
   }

   private void processFollowInternal(StreamFollowEvent var1) {
      try {
         if (!var1.id.isEmpty()) {
            String var2 = "FOLLOW:" + var1.id;
            synchronized (this.recentIds) {
               if (this.recentIds.containsKey(var2)) {
                  return;
               }

               this.recentIds.put(var2, Boolean.TRUE);
            }
         }

         if (this.blockedUsers != null && this.blockedUsers.isBlocked(var1.username, var1.displayName)) {
            return;
         }

         StreamRequestManager var9 = this.requestManager;
         if (var9 != null && !var1.isLike()) {
            var9.recordFollower(var1.platform, var1.username, var1.displayName);
         }

         if (var1.isLike()) {
            this.likeQueue.offer(var1);
         } else {
            this.followQueue.offer(var1);
         }

         for (Consumer var4 : this.followListeners) {
            try {
               var4.accept(var1);
            } catch (Throwable var6) {
               Nebula.LOG.warn("[StreamBridge] Follow listener error", var6);
            }
         }
      } catch (Throwable var8) {
         Nebula.LOG.warn("[StreamBridge] Pipeline follow processing failed", var8);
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

   public int drainFollows(List<? super StreamFollowEvent> var1, int var2) {
      if (var2 <= 0) {
         return 0;
      }

      int var3 = this.followQueue.drainTo(var1, var2);
      if (var3 < var2) {
         var3 += this.likeQueue.drainTo(var1, var2 - var3);
      }

      return var3;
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

   public int drainAllFollows(List<? super StreamFollowEvent> var1) {
      int var2 = this.followQueue.drainAll(var1);
      return var2 + this.likeQueue.drainAll(var1);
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

   public int snapshotLatestFollows(List<? super StreamFollowEvent> var1, int var2) {
      if (var2 <= 0) {
         return 0;
      }

      int var3 = this.followQueue.snapshotLatest(var1, var2);
      if (var3 < var2) {
         var3 += this.likeQueue.snapshotLatest(var1, var2 - var3);
      }

      return var3;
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

   public StreamFollowEvent pollFollow() {
      StreamFollowEvent var1 = this.followQueue.poll();
      return var1 != null ? var1 : this.likeQueue.poll();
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

   public void addFollowListener(Consumer<StreamFollowEvent> var1) {
      if (var1 != null) {
         this.followListeners.add(var1);
      }
   }

   public void removeFollowListener(Consumer<StreamFollowEvent> var1) {
      if (var1 != null) {
         this.followListeners.remove(var1);
      }
   }

   public void clearQueues() {
      this.chatQueue.clear();
      this.alertQueue.clear();
      this.feedbackQueue.clear();
      this.followQueue.clear();
      this.likeQueue.clear();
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
