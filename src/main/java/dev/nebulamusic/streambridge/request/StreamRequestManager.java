package dev.nebulamusicmusic.streambridge.request;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.gui.LiveRequestOverlay;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.NativeMusicHub;
import dev.nebulamusicmusic.media.PlaylistManager;
import dev.nebulamusicmusic.render.TopBar;
import dev.nebulamusicmusic.streambridge.filtering.RequestBlacklistManager;
import dev.nebulamusicmusic.streambridge.pipeline.ChatMessagePipeline;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public final class StreamRequestManager {
   private static final int USER_COOLDOWN_CACHE_LIMIT = 512;
   private static final int KNOWN_ROLE_CACHE_LIMIT = 2048;
   private static final int RECENT_MSG_DEDUP_LIMIT = 256;
   private static final int REQUEST_HISTORY_LIMIT = 30;
   private final ChatMessagePipeline pipeline;
   private final RequestBlacklistManager requestBlacklist;
   private final CopyOnWriteArrayList<QueuedSongRequest> pendingRequests = new CopyOnWriteArrayList<>();
   private final CopyOnWriteArrayList<QueuedSongRequest> pendingApprovals = new CopyOnWriteArrayList<>();
   private final CopyOnWriteArrayList<QueuedSongRequest> requestHistory = new CopyOnWriteArrayList<>();
   private final ConcurrentHashMap<String, Long> userCooldownUntilMs = new ConcurrentHashMap<>();
   private final Set<String> knownFollowers = ConcurrentHashMap.newKeySet();
   private final Set<String> knownGifters = ConcurrentHashMap.newKeySet();
   private final ConcurrentHashMap<String, Long> knownGifterMaxIdr = new ConcurrentHashMap<>();
   private final Set<String> usersSearching = ConcurrentHashMap.newKeySet();
   private final Set<String> activeVoteSkipUsers = ConcurrentHashMap.newKeySet();
   private final AtomicInteger inFlightLookups = new AtomicInteger(0);
   private final Object queueLock = new Object();
   private final Map<String, Boolean> recentMessageIds = new LinkedHashMap<String, Boolean>(272, 0.75F, false) {
      @Override
      protected boolean removeEldestEntry(Entry<String, Boolean> var1) {
         return this.size() > 256;
      }
   };
   private volatile BiFunction<String, String, NativeAudioPlayer.NativeTrack> trackResolver = NativeMusicHub::resolveBestTrackForRequest;
   private volatile boolean customTrackResolverForTesting = false;
   private volatile Consumer<NativeAudioPlayer.NativeTrack> trackPlayer = NativeMusicHub::playRequestTrack;
   private volatile ExecutorService lookupPool;
   private volatile boolean active = true;
   private volatile long globalCooldownUntilMs = 0L;
   private volatile QueuedSongRequest currentRequest = null;
   private volatile String currentRequesterName = "";
   private volatile StreamPlatform currentRequesterPlatform = null;
   private volatile String currentRequestedTrackKey = "";
   private volatile NativeAudioPlayer.NativeTrack lastObservedTrack = null;
   private volatile boolean playbackDispatchInFlight = false;
   private volatile boolean autoBgmPlaying = false;
   private volatile int bgmTrackCursor = 0;
   private volatile String voteSkipTrackKey = "";
   private volatile String lastBlacklistStatus = "";
   private volatile long lastBlacklistStatusMs = 0L;

   public StreamRequestManager(ChatMessagePipeline var1) {
      this(var1, new RequestBlacklistManager());
   }

   public StreamRequestManager(ChatMessagePipeline var1, RequestBlacklistManager var2) {
      this.pipeline = var1;
      this.requestBlacklist = var2 != null ? var2 : new RequestBlacklistManager();
      this.ensureLookupPool();
   }

   public void setPlaybackHooksForTesting(BiFunction<String, String, NativeAudioPlayer.NativeTrack> var1, Consumer<NativeAudioPlayer.NativeTrack> var2) {
      this.customTrackResolverForTesting = var1 != null;
      this.trackResolver = var1 != null ? var1 : NativeMusicHub::resolveBestTrackForRequest;
      this.trackPlayer = var2 != null ? var2 : NativeMusicHub::playRequestTrack;
   }

   private synchronized void ensureLookupPool() {
      if (this.lookupPool == null || this.lookupPool.isShutdown()) {
         this.active = true;
         this.lookupPool = Executors.newFixedThreadPool(2, var0 -> {
            Thread var1 = new Thread(var0, "LyricsZymu-StreamRequest");
            var1.setDaemon(true);
            return var1;
         });
      }
   }

   private boolean markMessageProcessed(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         synchronized (this.recentMessageIds) {
            if (this.recentMessageIds.containsKey(var1)) {
               return false;
            }

            this.recentMessageIds.put(var1, Boolean.TRUE);
            return true;
         }
      } else {
         return true;
      }
   }

   public boolean handleFilteredMessage(IncomingChatMessage var1) {
      if (this.active && var1 != null) {
         StreamRequestCommandParser.ParsedCommand var2 = StreamRequestCommandParser.parse(var1);
         if (var2 == null) {
            return false;
         }

         if (!this.markMessageProcessed(var1.id)) {
            return false;
         }

         NebulaConfig var3 = ConfigManager.get();
         if (var3 != null && var3.streamRequestEnabled) {
            long var4 = System.currentTimeMillis();
            String var6 = var1.displayName != null && !var1.displayName.isEmpty()
               ? var1.displayName
               : (var1.username != null && !var1.username.isEmpty() ? var1.username : "Viewer");
            String var7 = buildUserKey(var1.platform, var1.username, var6);
            if (var2.type == StreamRequestCommandParser.CommandType.CANCEL_OWN) {
               return this.handleCancelOwnCommand(var1.platform, var6, var7, var4);
            }

            if (var2.type == StreamRequestCommandParser.CommandType.HOST_SKIP) {
               return this.handleHostSkipCommand(var1.platform, var1.role, var6, var4);
            }

            if (var2.type == StreamRequestCommandParser.CommandType.VOTE_SKIP) {
               return this.handleVoteSkipCommand(var1.platform, var6, var7, var3, var4);
            }

            RequestAccessMode var8 = var3.streamRequestAccess != null ? var3.streamRequestAccess : RequestAccessMode.ALL;
            boolean var9 = this.isKnownFollower(var1.platform, var1.username, var6);
            boolean var10 = this.isKnownGifter(var1.platform, var1.username, var6);
            int var11 = Math.max(50, var3.streamTimerCoinRateIdr);
            long var12 = StreamRequestRules.estimateDonationIdr(var1.platform, var1.amountNumeric, var1.currency, var11);
            long var14 = this.knownGifterAmountIdr(var1.platform, var1.username, var6);
            long var16 = StreamRequestRules.clampMinDonationIdr(var3.streamRequestMinDonationIdr);
            if (!var8.isAllowed(var1.role, var1.amountNumeric, var9, var10, var16, var12, var14)) {
               boolean var29 = var8 == RequestAccessMode.DONOR_ONLY && var16 > 0L && (var12 > 0L || var10 || var14 > 0L || var1.role == PlatformRoleKind.DONOR);
               this.emitFeedback(
                  new StreamHudFeedbackEvent(
                     var29 ? StreamHudFeedbackEvent.FeedbackKind.REJECTED_MIN_DONATION : StreamHudFeedbackEvent.FeedbackKind.REJECTED_PERMISSION,
                     var1.platform,
                     var6,
                     "",
                     var29
                        ? "Min. donasi Rp " + formatNumberCompact(var16) + " untuk !sr (" + formatHandle(var6) + ")"
                        : "!sr khusus " + var8.label + " (" + formatHandle(var6) + ")",
                     var4
                  )
               );
               return false;
            }

            String var18 = this.requestBlacklist != null ? this.requestBlacklist.findMatch(var2.query) : null;
            if (var18 != null) {
               this.emitBlacklistRejection(var1.platform, var6, var2.query, var18, "Stage 1", var4);
               return false;
            }

            boolean var19 = var1.role == PlatformRoleKind.HOST || var1.role == PlatformRoleKind.MOD;
            int var20 = Math.max(0, var3.streamRequestGlobalCooldownSec);
            if (!var19 && var20 > 0) {
               long var21 = this.globalCooldownUntilMs - var4;
               if (var21 > 0L) {
                  long var33 = Math.max(1L, (var21 + 999L) / 1000L);
                  this.emitFeedback(
                     new StreamHudFeedbackEvent(
                        StreamHudFeedbackEvent.FeedbackKind.REJECTED_COOLDOWN_GLOBAL, var1.platform, var6, "", "Global cooldown request (" + var33 + "d)", var4
                     )
                  );
                  return false;
               }
            }

            int var30 = Math.max(0, var3.streamRequestUserCooldownSec);
            if (!var19 && var30 > 0) {
               Long var22 = this.userCooldownUntilMs.get(var7);
               if (var22 != null && var22 > var4) {
                  long var32 = var22 - var4;
                  this.emitFeedback(
                     new StreamHudFeedbackEvent(
                        StreamHudFeedbackEvent.FeedbackKind.REJECTED_COOLDOWN_USER,
                        var1.platform,
                        var6,
                        "",
                        formatHandle(var6) + " cooldown (" + formatDurationShort(var32) + ")",
                        var4
                     )
                  );
                  return false;
               }
            }

            if (!this.usersSearching.add(var7)) {
               return false;
            }

            int var31 = clampMaxQueue(var3.streamRequestMaxQueue);
            int var23 = clampMaxPerUser(var3.streamRequestMaxPerUser);
            synchronized (this.queueLock) {
               this.pruneStalePendingUnsafe();
               if (!var19 && this.countPendingByUserUnsafe(var7) >= var23) {
                  this.usersSearching.remove(var7);
                  this.emitFeedback(
                     new StreamHudFeedbackEvent(
                        StreamHudFeedbackEvent.FeedbackKind.REJECTED_QUEUE_FULL,
                        var1.platform,
                        var6,
                        "",
                        "Batas antrean " + formatHandle(var6) + " penuh (maks " + var23 + " lagu)",
                        var4
                     )
                  );
                  return false;
               }

               int var25 = this.pendingRequests.size() + this.pendingApprovals.size() + this.inFlightLookups.get();
               if (var25 >= var31) {
                  this.usersSearching.remove(var7);
                  this.emitFeedback(
                     new StreamHudFeedbackEvent(
                        StreamHudFeedbackEvent.FeedbackKind.REJECTED_QUEUE_FULL,
                        var1.platform,
                        var6,
                        "",
                        "Antrean request penuh (maks " + var31 + " lagu)",
                        var4
                     )
                  );
                  return false;
               }

               this.inFlightLookups.incrementAndGet();
               if (!var19) {
                  if (var20 > 0) {
                     this.globalCooldownUntilMs = var4 + var20 * 1000L;
                  }

                  if (var30 > 0) {
                     this.putUserCooldown(var7, var4 + var30 * 1000L, var4);
                  }
               }
            }

            String var34 = var3.liveReqMusicProvider != null && !var3.liveReqMusicProvider.isBlank()
               ? var3.liveReqMusicProvider
               : var3.streamRequestSourcePriority;
            String var35 = NebulaConfig.normalizeLiveReqProvider(var34);
            this.ensureLookupPool();
            ExecutorService var26 = this.lookupPool;
            if (var26 != null && !var26.isShutdown()) {
               AtomicBoolean var27 = new AtomicBoolean(true);
               var26.execute(() -> {
                  try {
                     this.resolveAndEnqueue(var1, var2.query, var6, var7, var19, var31, var23, var35, var12, var14, var27);
                  } catch (Throwable var18x) {
                     Nebula.LOG.warn("[StreamRequest] Failed processing request '{}'", new Object[]{var2.query, var18x});
                  } finally {
                     if (var27.compareAndSet(true, false)) {
                        this.inFlightLookups.decrementAndGet();
                     }

                     this.usersSearching.remove(var7);
                  }
               });
               return true;
            } else {
               this.inFlightLookups.decrementAndGet();
               this.usersSearching.remove(var7);
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean handleCancelOwnCommand(StreamPlatform var1, String var2, String var3, long var4) {
      QueuedSongRequest var6 = null;
      synchronized (this.queueLock) {
         for (int var8 = this.pendingApprovals.size() - 1; var8 >= 0; var8--) {
            QueuedSongRequest var9 = this.pendingApprovals.get(var8);
            if (var9 != null && var3.equals(buildUserKey(var9.platform, var9.requesterUsername, var9.requesterDisplayName))) {
               var6 = this.pendingApprovals.remove(var8);
               break;
            }
         }

         if (var6 == null) {
            for (int var13 = this.pendingRequests.size() - 1; var13 >= 0; var13--) {
               QueuedSongRequest var14 = this.pendingRequests.get(var13);
               if (var14 != null && var3.equals(buildUserKey(var14.platform, var14.requesterUsername, var14.requesterDisplayName))) {
                  var6 = this.pendingRequests.remove(var13);
                  break;
               }
            }
         }
      }

      if (var6 == null) {
         this.emitFeedback(
            new StreamHudFeedbackEvent(StreamHudFeedbackEvent.FeedbackKind.INFO, var1, var2, "", "Tidak ada request antrean dari " + formatHandle(var2), var4)
         );
         return false;
      } else {
         this.userCooldownUntilMs.remove(var3);
         String var12 = var6.track != null && var6.track.title != null && !var6.track.title.isBlank() ? var6.track.title : var6.query;
         this.emitFeedback(
            new StreamHudFeedbackEvent(
               StreamHudFeedbackEvent.FeedbackKind.INFO, var1, var2, var12, "Request dibatalkan (" + formatHandle(var2) + "): " + var12, var4
            )
         );
         return true;
      }
   }

   private boolean handleHostSkipCommand(StreamPlatform var1, PlatformRoleKind var2, String var3, long var4) {
      if (var2 != PlatformRoleKind.HOST && var2 != PlatformRoleKind.MOD) {
         this.emitFeedback(
            new StreamHudFeedbackEvent(StreamHudFeedbackEvent.FeedbackKind.REJECTED_PERMISSION, var1, var3, "", "!skip khusus Host / Moderator", var4)
         );
         return false;
      } else {
         this.skipCurrentRequest();
         this.emitFeedback(
            new StreamHudFeedbackEvent(StreamHudFeedbackEvent.FeedbackKind.INFO, var1, var3, "", "Lagu di-skip oleh " + formatHandle(var3), var4)
         );
         return true;
      }
   }

   private boolean handleVoteSkipCommand(StreamPlatform var1, String var2, String var3, NebulaConfig var4, long var5) {
      int var7 = var4 != null ? StreamRequestRules.clampVoteSkipThreshold(var4.streamRequestVoteSkipThreshold) : 0;
      if (var7 <= 0) {
         this.emitFeedback(new StreamHudFeedbackEvent(StreamHudFeedbackEvent.FeedbackKind.INFO, var1, var2, "", "Vote-skip sedang dimatikan", var5));
         return false;
      }

      NativeAudioPlayer var8 = NativeAudioPlayer.get();
      NativeAudioPlayer.NativeTrack var9 = var8.activeTrack();
      String var10 = !this.currentRequestedTrackKey.isEmpty() ? this.currentRequestedTrackKey : (var9 != null ? var9.key() : "");
      if (!var10.isEmpty() && (this.hasActiveRequest() || var8.isActive())) {
         int var11;
         synchronized (this.queueLock) {
            if (!var10.equals(this.voteSkipTrackKey)) {
               this.voteSkipTrackKey = var10;
               this.activeVoteSkipUsers.clear();
            }

            this.activeVoteSkipUsers.add(var3);
            var11 = this.activeVoteSkipUsers.size();
         }

         if (var11 >= var7) {
            this.activeVoteSkipUsers.clear();
            this.skipCurrentRequest();
            TopBar.pushStreamNotice("Vote-skip tercapai (" + var11 + "/" + var7 + "), melewati lagu!", false);
            this.emitFeedback(
               new StreamHudFeedbackEvent(StreamHudFeedbackEvent.FeedbackKind.INFO, var1, var2, "", "Vote-skip tercapai (" + var11 + "/" + var7 + ")", var5)
            );
         } else {
            this.emitFeedback(
               new StreamHudFeedbackEvent(
                  StreamHudFeedbackEvent.FeedbackKind.INFO, var1, var2, "", "Vote-skip (" + var11 + "/" + var7 + ") oleh " + formatHandle(var2), var5
               )
            );
         }

         return true;
      } else {
         return false;
      }
   }

   private void resolveAndEnqueue(
      IncomingChatMessage var1,
      String var2,
      String var3,
      String var4,
      boolean var5,
      int var6,
      int var7,
      String var8,
      long var9,
      long var11,
      AtomicBoolean var13
   ) {
      if (this.active) {
         String var14 = var1.platform != null ? var1.platform.name() : "CHAT";
         NativeAudioPlayer.NativeTrack var15 = this.customTrackResolverForTesting
            ? this.trackResolver.apply(var2, var8)
            : NativeMusicHub.resolveBestTrackForRequest(var2, var8, var3, var14);
         long var16 = System.currentTimeMillis();
         if (var15 == null) {
            if (!var5) {
               this.userCooldownUntilMs.remove(var4);
            }

            this.emitFeedback(
               new StreamHudFeedbackEvent(StreamHudFeedbackEvent.FeedbackKind.NOT_FOUND, var1.platform, var3, "", "Lagu tidak ditemukan: " + var2, var16)
            );
         } else {
            NebulaConfig var18 = ConfigManager.get();
            long var19 = var18 != null ? StreamRequestRules.clampMinDonationIdr(var18.streamRequestMinDonationIdr) : 0L;
            boolean var21 = StreamRequestRules.meetsMinDonation(var1.role, var9, var11, var19);
            int var22 = var18 != null ? var18.streamRequestMaxDurationSec : 480;
            int var23 = var18 != null ? var18.streamRequestDonorMaxDurationSec : 900;
            if (!StreamRequestRules.isDurationAllowed(var15.durationMs, var1.role, var21, var22, var23)) {
               if (!var5) {
                  this.userCooldownUntilMs.remove(var4);
               }

               long var43 = var21 ? Math.max(var22, var23) : var22;
               this.emitFeedback(
                  new StreamHudFeedbackEvent(
                     StreamHudFeedbackEvent.FeedbackKind.REJECTED_DURATION,
                     var1.platform,
                     var3,
                     var15.title,
                     "Durasi lagu terlalu lama (" + formatDurationShort(var15.durationMs) + " > maks " + formatDurationShort(var43 * 1000L) + ")",
                     var16
                  )
               );
            } else {
               String var24 = this.requestBlacklist != null ? this.requestBlacklist.findTrackMatch(var2, var15) : null;
               if (var24 != null) {
                  if (!var5) {
                     this.userCooldownUntilMs.remove(var4);
                  }

                  String var44 = var15.title != null && !var15.title.isEmpty() ? var15.title : var2;
                  this.emitBlacklistRejection(var1.platform, var3, var44, var24, "Stage 2", var16);
               } else {
                  double var25 = var9 > 0L ? var9 : Math.max(0.0, var1.amountNumeric);
                  QueuedSongRequest var27 = new QueuedSongRequest(
                     "sr-" + UUID.randomUUID(), var2, var15, var1.username, var3, var1.platform, var1.role, var25, var16, var1.avatarUrl
                  );
                  boolean var28 = var18 == null || var18.streamRequestAutoPlay;
                  boolean var29 = var18 != null && var18.streamRequestRequireApproval && !var5;
                  boolean var30 = var18 == null || var18.streamRequestDonorPriority;
                  boolean var31 = false;
                  boolean var32 = false;
                  synchronized (this.queueLock) {
                     if (var13 != null && var13.compareAndSet(true, false)) {
                        this.inFlightLookups.decrementAndGet();
                     }

                     if (!this.active) {
                        return;
                     }

                     this.pruneStalePendingUnsafe();
                     NativeAudioPlayer var34 = NativeAudioPlayer.get();
                     boolean var35 = NativeMusicHub.isResolvingPlayback();
                     boolean var36 = var34.isActive()
                        && !var34.isPlaying()
                        && !var34.isBuffering()
                        && !var34.isResolvingAudio()
                        && var34.statusMessage().startsWith("Selesai:");
                     boolean var37 = !this.playbackDispatchInFlight && !var35 && (!var34.isActive() || var36 || this.autoBgmPlaying);
                     NativeAudioPlayer.NativeTrack var38 = !var36 && !this.autoBgmPlaying && var34.isActive() ? var34.activeTrack() : null;
                     NativeAudioPlayer.NativeTrack var39 = !var36 && this.currentRequest != null ? this.currentRequest.track : null;
                     if (this.isDuplicateInActiveOrPendingUnsafe(var15, var38, var39)) {
                        if (!var5) {
                           this.userCooldownUntilMs.remove(var4);
                        }

                        Nebula.LOG.info("[StreamRequest] Abaikan request duplikat '{}' dari {}", var15.title, var3);
                        this.emitFeedback(
                           new StreamHudFeedbackEvent(
                              StreamHudFeedbackEvent.FeedbackKind.REJECTED_DUPLICATE,
                              var1.platform,
                              var3,
                              var15.title,
                              "Lagu sudah ada di antrean: " + var15.title,
                              var16
                           )
                        );
                        return;
                     }

                     if (!var5 && this.countPendingByUserUnsafe(var4) >= var7) {
                        this.userCooldownUntilMs.remove(var4);
                        this.emitFeedback(
                           new StreamHudFeedbackEvent(
                              StreamHudFeedbackEvent.FeedbackKind.REJECTED_QUEUE_FULL,
                              var1.platform,
                              var3,
                              var15.title,
                              "Batas antrean " + formatHandle(var3) + " penuh (maks " + var7 + " lagu)",
                              var16
                           )
                        );
                        return;
                     }

                     if (var29) {
                        if (this.pendingRequests.size() + this.pendingApprovals.size() >= var6) {
                           if (!var5) {
                              this.userCooldownUntilMs.remove(var4);
                           }

                           this.emitFeedback(
                              new StreamHudFeedbackEvent(
                                 StreamHudFeedbackEvent.FeedbackKind.REJECTED_QUEUE_FULL,
                                 var1.platform,
                                 var3,
                                 var15.title,
                                 "Antrean request penuh (maks " + var6 + " lagu)",
                                 var16
                              )
                           );
                           return;
                        }

                        int var45 = StreamRequestRules.computeQueueInsertionIndex(this.pendingApprovals, var27, var30, var19);
                        this.pendingApprovals.add(var45, var27);
                        var32 = true;
                     } else if (var28 && var37 && this.pendingRequests.isEmpty()) {
                        var31 = true;
                        this.autoBgmPlaying = false;
                        this.playbackDispatchInFlight = true;
                        this.setCurrentRequestMetadata(var27, var15);
                     } else {
                        if (this.pendingRequests.size() + this.pendingApprovals.size() >= var6) {
                           if (!var5) {
                              this.userCooldownUntilMs.remove(var4);
                           }

                           this.emitFeedback(
                              new StreamHudFeedbackEvent(
                                 StreamHudFeedbackEvent.FeedbackKind.REJECTED_QUEUE_FULL,
                                 var1.platform,
                                 var3,
                                 var15.title,
                                 "Antrean request penuh (maks " + var6 + " lagu)",
                                 var16
                              )
                           );
                           return;
                        }

                        int var40 = StreamRequestRules.computeQueueInsertionIndex(this.pendingRequests, var27, var30, var19);
                        this.pendingRequests.add(var40, var27);
                     }
                  }

                  if (var32) {
                     TopBar.pushStreamNotice("Approval !sr: " + var15.title + " (" + var27.requesterHandle() + ")", false);
                     this.emitFeedback(
                        new StreamHudFeedbackEvent(
                           StreamHudFeedbackEvent.FeedbackKind.PENDING_APPROVAL,
                           var1.platform,
                           var3,
                           var15.title,
                           "Menunggu persetujuan: " + var15.title + " (" + var27.requesterHandle() + ")",
                           var16
                        )
                     );
                  } else {
                     this.dispatchAcceptedRequest(var27, var15, var31, var16);
                  }
               }
            }
         }
      }
   }

   private void dispatchAcceptedRequest(QueuedSongRequest var1, NativeAudioPlayer.NativeTrack var2, boolean var3, long var4) {
      String var6 = var2.artist != null && !var2.artist.isBlank() ? var2.artist.trim() : "YT Music";
      String var7 = "Live Req: " + var2.title + " - " + var6 + " (" + var1.requesterHandle() + ")";
      if (var1.isYtBridgeSource()) {
         TopBar.pushStreamNotice(var7, false);
      }

      LiveRequestOverlay.onRequestEnqueued(var1);
      if (var3) {
         this.recordHistoryEntry(var1);

         try {
            this.trackPlayer.accept(var2);
         } finally {
            this.playbackDispatchInFlight = false;
         }

         this.emitFeedback(
            new StreamHudFeedbackEvent(
               StreamHudFeedbackEvent.FeedbackKind.NOW_PLAYING,
               var1.platform,
               var1.requesterDisplayName,
               var2.title,
               var1.isYtBridgeSource() ? var7 : "♪ Memutar " + var2.title + " (Req: " + var1.requesterHandle() + ")",
               var4
            )
         );
      } else {
         this.emitFeedback(
            new StreamHudFeedbackEvent(
               StreamHudFeedbackEvent.FeedbackKind.QUEUED,
               var1.platform,
               var1.requesterDisplayName,
               var2.title,
               var1.isYtBridgeSource() ? var7 : "♪ " + var2.title + " ditambahkan oleh " + var1.requesterHandle(),
               var4
            )
         );
      }
   }

   public boolean onPlayerTrackCompleted(NativeAudioPlayer.NativeTrack var1) {
      if (!this.active) {
         return false;
      }

      NebulaConfig var2 = ConfigManager.get();
      boolean var3 = var2 == null || var2.streamRequestAutoPlay;
      QueuedSongRequest var4 = null;
      boolean var5 = false;
      synchronized (this.queueLock) {
         if (this.playbackDispatchInFlight) {
            return false;
         }

         if (var1 != null
            && this.currentRequest != null
            && this.currentRequest.track != null
            && var1 != this.currentRequest.track
            && !this.currentRequest.trackKey().equals(var1.key())) {
            return false;
         }

         var5 = this.currentRequest != null;
         this.pruneStalePendingUnsafe();
         if (var3 && !this.pendingRequests.isEmpty()) {
            var4 = this.pendingRequests.remove(0);
            this.autoBgmPlaying = false;
            this.playbackDispatchInFlight = true;
            this.setCurrentRequestMetadata(var4, var4.track);
         } else {
            this.clearCurrentRequestMetadata();
            this.lastObservedTrack = null;
         }
      }

      if (var4 == null) {
         return var5 ? this.tryStartAutoBgmFallback() : false;
      }

      this.recordHistoryEntry(var4);

      try {
         this.trackPlayer.accept(var4.track);
      } finally {
         this.playbackDispatchInFlight = false;
      }

      this.emitFeedback(
         new StreamHudFeedbackEvent(
            StreamHudFeedbackEvent.FeedbackKind.NOW_PLAYING,
            var4.platform,
            var4.requesterDisplayName,
            var4.track.title,
            "♪ Memutar " + var4.track.title + " (Req: " + var4.requesterHandle() + ")",
            System.currentTimeMillis()
         )
      );
      return true;
   }

   public boolean startNextPendingIfIdle() {
      if (!this.active) {
         return false;
      }

      NebulaConfig var1 = ConfigManager.get();
      if (var1 != null && !var1.streamRequestAutoPlay) {
         return false;
      }

      NativeAudioPlayer var2 = NativeAudioPlayer.get();
      boolean var3 = var2.isActive() && !var2.isPlaying() && !var2.isBuffering() && !var2.isResolvingAudio() && var2.statusMessage().startsWith("Selesai:");
      return !this.playbackDispatchInFlight && !NativeMusicHub.isResolvingPlayback() && (!var2.isActive() || var3 || this.autoBgmPlaying)
         ? this.playNextPendingRequest()
         : false;
   }

   public boolean playNextPendingRequest() {
      if (!this.active) {
         return false;
      }

      QueuedSongRequest var1;
      synchronized (this.queueLock) {
         if (this.playbackDispatchInFlight) {
            return false;
         }

         this.pruneStalePendingUnsafe();
         if (this.pendingRequests.isEmpty()) {
            return false;
         }

         var1 = this.pendingRequests.remove(0);
         this.autoBgmPlaying = false;
         this.playbackDispatchInFlight = true;
         this.setCurrentRequestMetadata(var1, var1.track);
      }

      this.recordHistoryEntry(var1);

      try {
         this.trackPlayer.accept(var1.track);
      } finally {
         this.playbackDispatchInFlight = false;
      }

      this.emitFeedback(
         new StreamHudFeedbackEvent(
            StreamHudFeedbackEvent.FeedbackKind.NOW_PLAYING,
            var1.platform,
            var1.requesterDisplayName,
            var1.track.title,
            "♪ Memutar " + var1.track.title + " (Req: " + var1.requesterHandle() + ")",
            System.currentTimeMillis()
         )
      );
      return true;
   }

   public void tickPlaybackSync() {
      if (this.active) {
         NativeAudioPlayer var1 = NativeAudioPlayer.get();
         NativeAudioPlayer.NativeTrack var2 = var1.activeTrack();
         boolean var3 = var1.isActive() && !var1.isPlaying() && !var1.isBuffering() && !var1.isResolvingAudio() && var1.statusMessage().startsWith("Selesai:");
         boolean var4 = !this.playbackDispatchInFlight && !NativeMusicHub.isResolvingPlayback() && (!var1.isActive() || var2 == null) || var3;
         if (var4) {
            boolean var15 = this.currentRequest != null;
            if (var3 && !this.playbackDispatchInFlight) {
               NebulaConfig var16 = ConfigManager.get();
               boolean var18 = var16 == null || var16.streamRequestAutoPlay;
               if (var18 && !this.pendingRequests.isEmpty() && this.playNextPendingRequest()) {
                  return;
               }
            }

            if (!this.playbackDispatchInFlight && (this.currentRequest != null || !this.currentRequesterName.isEmpty())) {
               synchronized (this.queueLock) {
                  if (!this.playbackDispatchInFlight) {
                     this.clearCurrentRequestMetadata();
                     this.lastObservedTrack = null;
                  }
               }

               if (var3 && var15) {
                  this.tryStartAutoBgmFallback();
               }
            } else if (!this.playbackDispatchInFlight && this.autoBgmPlaying && !var1.isActive()) {
               this.autoBgmPlaying = false;
            }
         } else if (var2 != null && var2 != this.lastObservedTrack) {
            QueuedSongRequest var5 = null;
            synchronized (this.queueLock) {
               if (var2 == this.lastObservedTrack) {
                  return;
               }

               this.lastObservedTrack = var2;
               QueuedSongRequest var7 = this.currentRequest;
               if (var7 != null && (var7.track == var2 || var7.trackKey().equals(var2.key()))) {
                  this.pruneStalePendingUnsafe();
                  return;
               }

               QueuedSongRequest var8 = null;

               for (QueuedSongRequest var10 : this.pendingRequests) {
                  if (var10.track == var2) {
                     var8 = var10;
                     break;
                  }
               }

               if (var8 == null) {
                  String var19 = var2.key();

                  for (QueuedSongRequest var11 : this.pendingRequests) {
                     if (var11.trackKey().equals(var19)) {
                        var8 = var11;
                        break;
                     }
                  }
               }

               if (var8 != null) {
                  this.pendingRequests.remove(var8);
                  this.autoBgmPlaying = false;
                  this.setCurrentRequestMetadata(var8, var2);
                  var5 = var8;
               } else {
                  this.clearCurrentRequestMetadata();
               }

               this.pruneStalePendingUnsafe();
            }

            if (var5 != null) {
               this.recordHistoryEntry(var5);
               this.emitFeedback(
                  new StreamHudFeedbackEvent(
                     StreamHudFeedbackEvent.FeedbackKind.NOW_PLAYING,
                     var5.platform,
                     var5.requesterDisplayName,
                     var2.title,
                     "♪ Memutar " + var2.title + " (Req: " + var5.requesterHandle() + ")",
                     System.currentTimeMillis()
                  )
               );
            }
         }
      }
   }

   public boolean tryStartAutoBgmFallback() {
      NebulaConfig var1 = ConfigManager.get();
      if (var1 != null && var1.streamRequestAutoBgmFallback && var1.streamRequestAutoPlay) {
         try {
            PlaylistManager var2 = PlaylistManager.get();
            List var3 = var2.playlists();
            if (var3 != null && !var3.isEmpty()) {
               PlaylistManager.Playlist var4 = null;
               String var5 = var1.streamRequestBgmPlaylistId != null ? var1.streamRequestBgmPlaylistId.trim() : "";
               if (!var5.isEmpty()) {
                  for (PlaylistManager.Playlist var7 : (Iterable<PlaylistManager.Playlist>)(Iterable<?>)var3) {
                     if (var7 != null && var5.equals(var7.id) && var7.tracks != null && !var7.tracks.isEmpty()) {
                        var4 = var7;
                        break;
                     }
                  }
               }

               if (var4 == null) {
                  PlaylistManager.Playlist var9 = var2.selectedPlaylist();
                  if (var9 != null && var9.tracks != null && !var9.tracks.isEmpty()) {
                     var4 = var9;
                  }
               }

               if (var4 == null) {
                  for (PlaylistManager.Playlist var12 : (Iterable<PlaylistManager.Playlist>)(Iterable<?>)var3) {
                     if (var12 != null && var12.tracks != null && !var12.tracks.isEmpty()) {
                        var4 = var12;
                        break;
                     }
                  }
               }

               if (var4 != null && var4.tracks != null && !var4.tracks.isEmpty()) {
                  int var11 = Math.abs(this.bgmTrackCursor++) % var4.tracks.size();
                  this.autoBgmPlaying = true;
                  var2.playPlaylist(var4.id, var11);
                  TopBar.pushStreamNotice("Auto-BGM: " + var4.name, false);
                  return true;
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } catch (Throwable var8) {
            this.autoBgmPlaying = false;
            Nebula.LOG.warn("[StreamRequest] Auto-BGM fallback failed", var8);
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean isAutoBgmPlaying() {
      return this.autoBgmPlaying;
   }

   private void pruneStalePendingUnsafe() {
      if (!this.pendingRequests.isEmpty()) {
         ArrayList var1 = null;

         for (QueuedSongRequest var3 : this.pendingRequests) {
            if (var3 == null || var3.track == null) {
               if (var1 == null) {
                  var1 = new ArrayList();
               }

               var1.add(var3);
            }
         }

         if (var1 != null) {
            this.pendingRequests.removeAll(var1);
         }
      }

      if (!this.pendingApprovals.isEmpty()) {
         ArrayList var4 = null;

         for (QueuedSongRequest var6 : this.pendingApprovals) {
            if (var6 == null || var6.track == null) {
               if (var4 == null) {
                  var4 = new ArrayList();
               }

               var4.add(var6);
            }
         }

         if (var4 != null) {
            this.pendingApprovals.removeAll(var4);
         }
      }
   }

   private void setCurrentRequestMetadata(QueuedSongRequest var1, NativeAudioPlayer.NativeTrack var2) {
      this.currentRequest = var1;
      this.currentRequesterName = var1.requesterDisplayName;
      this.currentRequesterPlatform = var1.platform;
      this.currentRequestedTrackKey = var2 != null ? var2.key() : var1.trackKey();
      this.lastObservedTrack = var2;
      this.voteSkipTrackKey = this.currentRequestedTrackKey;
      this.activeVoteSkipUsers.clear();
   }

   private void clearCurrentRequestMetadata() {
      this.currentRequest = null;
      this.currentRequesterName = "";
      this.currentRequesterPlatform = null;
      this.currentRequestedTrackKey = "";
      this.voteSkipTrackKey = "";
      this.activeVoteSkipUsers.clear();
   }

   private void recordHistoryEntry(QueuedSongRequest var1) {
      if (var1 != null && var1.track != null) {
         synchronized (this.queueLock) {
            if (!this.requestHistory.isEmpty()) {
               QueuedSongRequest var3 = this.requestHistory.get(0);
               if (var3 != null && var1.requestId.equals(var3.requestId)) {
                  return;
               }
            }

            this.requestHistory.add(0, var1);

            while (this.requestHistory.size() > 30) {
               this.requestHistory.remove(this.requestHistory.size() - 1);
            }
         }
      }
   }

   public List<QueuedSongRequest> pendingApprovalsSnapshot() {
      synchronized (this.queueLock) {
         this.pruneStalePendingUnsafe();
         return new ArrayList<>(this.pendingApprovals);
      }
   }

   public int pendingApprovalCount() {
      synchronized (this.queueLock) {
         this.pruneStalePendingUnsafe();
         return this.pendingApprovals.size();
      }
   }

   public boolean approveRequest(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         QueuedSongRequest var2 = null;
         boolean var3 = false;
         NebulaConfig var4 = ConfigManager.get();
         boolean var5 = var4 == null || var4.streamRequestAutoPlay;
         boolean var6 = var4 == null || var4.streamRequestDonorPriority;
         long var7 = var4 != null ? StreamRequestRules.clampMinDonationIdr(var4.streamRequestMinDonationIdr) : 0L;
         synchronized (this.queueLock) {
            this.pruneStalePendingUnsafe();

            for (QueuedSongRequest var11 : this.pendingApprovals) {
               if (var11 != null && var1.equals(var11.requestId)) {
                  var2 = var11;
                  break;
               }
            }

            if (var2 == null) {
               return false;
            }

            this.pendingApprovals.remove(var2);
            NativeAudioPlayer var17 = NativeAudioPlayer.get();
            boolean var18 = NativeMusicHub.isResolvingPlayback();
            boolean var12 = var17.isActive()
               && !var17.isPlaying()
               && !var17.isBuffering()
               && !var17.isResolvingAudio()
               && var17.statusMessage().startsWith("Selesai:");
            boolean var13 = !this.playbackDispatchInFlight && !var18 && (!var17.isActive() || var12 || this.autoBgmPlaying);
            if (var5 && var13 && this.pendingRequests.isEmpty()) {
               var3 = true;
               this.autoBgmPlaying = false;
               this.playbackDispatchInFlight = true;
               this.setCurrentRequestMetadata(var2, var2.track);
            } else {
               int var14 = StreamRequestRules.computeQueueInsertionIndex(this.pendingRequests, var2, var6, var7);
               this.pendingRequests.add(var14, var2);
            }
         }

         this.dispatchAcceptedRequest(var2, var2.track, var3, System.currentTimeMillis());
         return true;
      } else {
         return false;
      }
   }

   public boolean rejectApprovalRequest(String var1, boolean var2) {
      if (var1 != null && !var1.isEmpty()) {
         QueuedSongRequest var3 = null;
         synchronized (this.queueLock) {
            for (QueuedSongRequest var6 : this.pendingApprovals) {
               if (var6 != null && var1.equals(var6.requestId)) {
                  var3 = var6;
                  break;
               }
            }

            if (var3 == null) {
               return false;
            }

            this.pendingApprovals.remove(var3);
         }

         String var10 = buildUserKey(var3.platform, var3.requesterUsername, var3.requesterDisplayName);
         if (!var2) {
            this.userCooldownUntilMs.remove(var10);
         }

         String var11 = var3.track != null && var3.track.title != null && !var3.track.title.isBlank() ? var3.track.title : var3.query;
         if (var2 && this.requestBlacklist != null && var11 != null && !var11.isBlank()) {
            this.requestBlacklist.addKeyword(var11);
         }

         long var12 = System.currentTimeMillis();
         String var8 = var2 ? "Ditolak & di-blacklist: " + var11 : "Request ditolak: " + var11;
         TopBar.pushStreamNotice(var8, var2);
         this.emitFeedback(
            new StreamHudFeedbackEvent(
               var2 ? StreamHudFeedbackEvent.FeedbackKind.REJECTED_BLACKLIST : StreamHudFeedbackEvent.FeedbackKind.INFO,
               var3.platform,
               var3.requesterDisplayName,
               var11,
               var8,
               var12
            )
         );
         return true;
      } else {
         return false;
      }
   }

   public int approveAllPending() {
      List var1 = this.pendingApprovalsSnapshot();
      int var2 = 0;

      for (QueuedSongRequest var4 : (Iterable<QueuedSongRequest>)(Iterable<?>)var1) {
         if (var4 != null && this.approveRequest(var4.requestId)) {
            var2++;
         }
      }

      return var2;
   }

   public List<QueuedSongRequest> requestHistorySnapshot() {
      synchronized (this.queueLock) {
         return new ArrayList<>(this.requestHistory);
      }
   }

   public void clearHistory() {
      synchronized (this.queueLock) {
         this.requestHistory.clear();
      }
   }

   public boolean replayHistoryRequest(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         QueuedSongRequest var2 = null;
         synchronized (this.queueLock) {
            for (QueuedSongRequest var5 : this.requestHistory) {
               if (var5 != null && var1.equals(var5.requestId)) {
                  var2 = var5;
                  break;
               }
            }
         }

         if (var2 != null && var2.track != null) {
            long var16 = System.currentTimeMillis();
            QueuedSongRequest var17 = new QueuedSongRequest(
               "sr-replay-" + UUID.randomUUID(),
               var2.query,
               var2.track,
               var2.requesterUsername,
               var2.requesterDisplayName,
               var2.platform,
               var2.role,
               var2.donationAmount,
               var16,
               var2.requesterAvatarUrl
            );
            boolean var6 = false;
            NebulaConfig var7 = ConfigManager.get();
            boolean var8 = var7 == null || var7.streamRequestAutoPlay;
            synchronized (this.queueLock) {
               NativeAudioPlayer var10 = NativeAudioPlayer.get();
               boolean var11 = var10.isActive()
                  && !var10.isPlaying()
                  && !var10.isBuffering()
                  && !var10.isResolvingAudio()
                  && var10.statusMessage().startsWith("Selesai:");
               boolean var12 = !this.playbackDispatchInFlight && !NativeMusicHub.isResolvingPlayback() && (!var10.isActive() || var11 || this.autoBgmPlaying);
               if (var8 && var12 && this.pendingRequests.isEmpty()) {
                  var6 = true;
                  this.autoBgmPlaying = false;
                  this.playbackDispatchInFlight = true;
                  this.setCurrentRequestMetadata(var17, var17.track);
               } else {
                  this.pendingRequests.add(0, var17);
               }
            }

            this.dispatchAcceptedRequest(var17, var17.track, var6, var16);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public String skipAndBlacklistCurrentRequest() {
      QueuedSongRequest var1 = this.currentRequest;
      NativeAudioPlayer var2 = NativeAudioPlayer.get();
      NativeAudioPlayer.NativeTrack var3 = var1 != null && var1.track != null ? var1.track : var2.activeTrack();
      String var4 = "";
      if (var3 != null && var3.title != null && !var3.title.isBlank()) {
         var4 = var3.title.trim();
      } else if (var1 != null && var1.query != null && !var1.query.isBlank()) {
         var4 = var1.query.trim();
      }

      if (!var4.isEmpty() && this.requestBlacklist != null) {
         this.requestBlacklist.addKeyword(var4);
         long var5 = System.currentTimeMillis();
         this.lastBlacklistStatus = "Skip & Blacklist: " + var4;
         this.lastBlacklistStatusMs = var5;
         TopBar.pushStreamNotice("Skip + Blacklist: " + var4, true);
         this.emitFeedback(
            new StreamHudFeedbackEvent(
               StreamHudFeedbackEvent.FeedbackKind.REJECTED_BLACKLIST,
               var1 != null ? var1.platform : StreamPlatform.YOUTUBE,
               var1 != null ? var1.requesterDisplayName : "Streamer",
               var4,
               "Skip & Blacklist: " + var4,
               var5
            )
         );
      }

      this.skipCurrentRequest();
      return var4;
   }

   private void emitBlacklistRejection(StreamPlatform var1, String var2, String var3, String var4, String var5, long var6) {
      String var8 = "Request ditolak: masuk blacklist";
      this.lastBlacklistStatus = var8 + " (" + var4 + " · " + formatHandle(var2) + ")";
      this.lastBlacklistStatusMs = var6;
      Nebula.LOG.info("[StreamRequest] {} blocked ({}): requester='{}', target='{}', keyword='{}'", new Object[]{var8, var5, var2, var3, var4});
      TopBar.pushStreamNotice(var8, true);
      this.emitFeedback(new StreamHudFeedbackEvent(StreamHudFeedbackEvent.FeedbackKind.REJECTED_BLACKLIST, var1, var2, var3, var8, var6));
   }

   public String lastBlacklistStatus() {
      return this.lastBlacklistStatus;
   }

   public long lastBlacklistStatusMs() {
      return this.lastBlacklistStatusMs;
   }

   private void emitFeedback(StreamHudFeedbackEvent var1) {
      if (this.pipeline != null && var1 != null) {
         this.pipeline.submitFeedback(var1);
      }
   }

   private void putUserCooldown(String var1, long var2, long var4) {
      if (this.userCooldownUntilMs.size() >= 512) {
         Iterator var6 = this.userCooldownUntilMs.entrySet().iterator();

         while (var6.hasNext()) {
            Entry var7 = (Entry)var6.next();
            if ((Long)var7.getValue() <= var4) {
               var6.remove();
            }
         }

         if (this.userCooldownUntilMs.size() >= 512) {
            this.userCooldownUntilMs.clear();
         }
      }

      this.userCooldownUntilMs.put(var1, var2);
   }

   public QueuedSongRequest currentRequest() {
      return this.currentRequest;
   }

   public String currentRequesterName() {
      return this.currentRequesterName;
   }

   public StreamPlatform currentRequesterPlatform() {
      return this.currentRequesterPlatform;
   }

   public String currentRequestedTrackKey() {
      return this.currentRequestedTrackKey;
   }

   public boolean hasActiveRequest() {
      return this.currentRequest != null && !this.currentRequesterName.isEmpty();
   }

   public int currentVoteSkipCount() {
      return this.activeVoteSkipUsers.size();
   }

   public List<QueuedSongRequest> queuedRequestsSnapshot() {
      synchronized (this.queueLock) {
         this.pruneStalePendingUnsafe();
         return new ArrayList<>(this.pendingRequests);
      }
   }

   public int queuedCount() {
      synchronized (this.queueLock) {
         this.pruneStalePendingUnsafe();
         return this.pendingRequests.size();
      }
   }

   public boolean removeQueuedRequest(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         QueuedSongRequest var2 = null;
         synchronized (this.queueLock) {
            for (QueuedSongRequest var5 : this.pendingRequests) {
               if (var1.equals(var5.requestId)) {
                  var2 = var5;
                  break;
               }
            }

            if (var2 == null) {
               return false;
            }

            this.pendingRequests.remove(var2);
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean moveQueuedRequestToFront(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         synchronized (this.queueLock) {
            this.pruneStalePendingUnsafe();
            int var3 = -1;

            for (int var4 = 0; var4 < this.pendingRequests.size(); var4++) {
               if (var1.equals(this.pendingRequests.get(var4).requestId)) {
                  var3 = var4;
                  break;
               }
            }

            if (var3 <= 0) {
               return var3 == 0;
            }

            QueuedSongRequest var7 = this.pendingRequests.remove(var3);
            this.pendingRequests.add(0, var7);
            return true;
         }
      } else {
         return false;
      }
   }

   public QueuedSongRequest enqueueSimulatedRequest() {
      long var1 = System.currentTimeMillis();
      NativeAudioPlayer.NativeTrack var3 = new NativeAudioPlayer.NativeTrack(
         "ytbridge-sim-" + var1,
         "YT Music",
         "Night Dancer",
         "imase",
         "YouTube Music",
         210000L,
         "",
         null,
         "https://i.ytimg.com/vi/xtYdj145n5k/hqdefault.jpg",
         "https://music.youtube.com/watch?v=xtYdj145n5k",
         "",
         "xtYdj145n5k",
         false
      );
      var3.streamOnly = true;
      var3.bridgeRecommended = true;
      var3.activeStreamProvider = "youtube";
      var3.activeStreamVideoId = "xtYdj145n5k";
      var3.activeStreamClient = "YT Bridge";
      var3.requestQuery = "Night Dancer imase";
      QueuedSongRequest var4 = new QueuedSongRequest(
         "sr-sim-" + var1, "Night Dancer imase", var3, "surya_craft", "surya_craft", StreamPlatform.TIKTOK, PlatformRoleKind.SUB, 0.0, var1, ""
      );
      synchronized (this.queueLock) {
         this.pendingRequests.removeIf(var0 -> var0 != null && var0.requestId != null && var0.requestId.startsWith("sr-sim-"));
         this.pendingRequests.add(0, var4);

         while (this.pendingRequests.size() > 50) {
            this.pendingRequests.remove(this.pendingRequests.size() - 1);
         }
      }

      LiveRequestOverlay.onRequestEnqueued(var4);
      TopBar.pushStreamNotice("Live Req: Night Dancer - imase (@surya_craft)", false);
      this.emitFeedback(
         new StreamHudFeedbackEvent(
            StreamHudFeedbackEvent.FeedbackKind.QUEUED, StreamPlatform.TIKTOK, "surya_craft", var3.title, "Live Req: Night Dancer - imase (@surya_craft)", var1
         )
      );
      return var4;
   }

   public void skipCurrentRequest() {
      boolean var1 = this.hasActiveRequest();
      if (!this.playNextPendingRequest()) {
         synchronized (this.queueLock) {
            this.clearCurrentRequestMetadata();
            this.lastObservedTrack = null;
         }

         if (!var1 || !this.tryStartAutoBgmFallback()) {
            NativeAudioPlayer var5 = NativeAudioPlayer.get();
            if (var5.isActive()) {
               if (var5.queue().size() > 1) {
                  var5.next();
               } else {
                  var5.stop();
               }
            }

            this.tickPlaybackSync();
         }
      }
   }

   public void clearQueue() {
      synchronized (this.queueLock) {
         this.pendingRequests.clear();
         this.pendingApprovals.clear();
         this.clearCurrentRequestMetadata();
         this.lastObservedTrack = null;
         this.autoBgmPlaying = false;
      }
   }

   public void resetCooldowns() {
      this.userCooldownUntilMs.clear();
      this.globalCooldownUntilMs = 0L;
   }

   public synchronized void shutdown() {
      this.active = false;
      this.clearQueue();
      this.usersSearching.clear();
      this.knownFollowers.clear();
      this.knownGifters.clear();
      this.knownGifterMaxIdr.clear();
      this.resetCooldowns();
      synchronized (this.recentMessageIds) {
         this.recentMessageIds.clear();
      }

      if (this.lookupPool != null) {
         this.lookupPool.shutdownNow();
         this.lookupPool = null;
      }
   }

   public void recordFollower(StreamPlatform var1, String var2, String var3) {
      recordKnownUser(this.knownFollowers, var1, var2, var3);
   }

   public void recordGifter(StreamPlatform var1, String var2, String var3) {
      this.recordGifter(var1, var2, var3, 0L);
   }

   public void recordGifter(StreamPlatform var1, String var2, String var3, long var4) {
      recordKnownUser(this.knownGifters, var1, var2, var3);
      if (var4 > 0L) {
         recordKnownUserAmount(this.knownGifterMaxIdr, var1, var2, var3, var4);
      }
   }

   private boolean isKnownFollower(StreamPlatform var1, String var2, String var3) {
      return containsKnownUser(this.knownFollowers, var1, var2, var3);
   }

   private boolean isKnownGifter(StreamPlatform var1, String var2, String var3) {
      return containsKnownUser(this.knownGifters, var1, var2, var3);
   }

   private long knownGifterAmountIdr(StreamPlatform var1, String var2, String var3) {
      String var4 = var1 != null ? var1.name() : "YT";
      long var5 = 0L;
      if (var2 != null && !var2.isBlank()) {
         Long var7 = this.knownGifterMaxIdr.get(var4 + ":" + var2.trim().toLowerCase(Locale.ROOT));
         if (var7 != null && var7 > var5) {
            var5 = var7;
         }
      }

      if (var3 != null && !var3.isBlank()) {
         Long var8 = this.knownGifterMaxIdr.get(var4 + ":" + var3.trim().toLowerCase(Locale.ROOT));
         if (var8 != null && var8 > var5) {
            var5 = var8;
         }
      }

      return var5;
   }

   private static void recordKnownUser(Set<String> var0, StreamPlatform var1, String var2, String var3) {
      if (var0.size() >= 2048) {
         var0.clear();
      }

      String var4 = var1 != null ? var1.name() : "YT";
      if (var2 != null && !var2.isBlank()) {
         var0.add(var4 + ":" + var2.trim().toLowerCase(Locale.ROOT));
      }

      if (var3 != null && !var3.isBlank()) {
         var0.add(var4 + ":" + var3.trim().toLowerCase(Locale.ROOT));
      }
   }

   private static void recordKnownUserAmount(ConcurrentHashMap<String, Long> var0, StreamPlatform var1, String var2, String var3, long var4) {
      if (var0.size() >= 2048) {
         var0.clear();
      }

      String var6 = var1 != null ? var1.name() : "YT";
      if (var2 != null && !var2.isBlank()) {
         String var7 = var6 + ":" + var2.trim().toLowerCase(Locale.ROOT);
         var0.merge(var7, var4, Math::max);
      }

      if (var3 != null && !var3.isBlank()) {
         String var8 = var6 + ":" + var3.trim().toLowerCase(Locale.ROOT);
         var0.merge(var8, var4, Math::max);
      }
   }

   private static boolean containsKnownUser(Set<String> var0, StreamPlatform var1, String var2, String var3) {
      String var4 = var1 != null ? var1.name() : "YT";
      return var2 != null && !var2.isBlank() && var0.contains(var4 + ":" + var2.trim().toLowerCase(Locale.ROOT))
         ? true
         : var3 != null && !var3.isBlank() && var0.contains(var4 + ":" + var3.trim().toLowerCase(Locale.ROOT));
   }

   private int countPendingByUserUnsafe(String var1) {
      int var2 = 0;

      for (QueuedSongRequest var4 : this.pendingRequests) {
         if (var4 != null && var1.equals(buildUserKey(var4.platform, var4.requesterUsername, var4.requesterDisplayName))) {
            var2++;
         }
      }

      for (QueuedSongRequest var6 : this.pendingApprovals) {
         if (var6 != null && var1.equals(buildUserKey(var6.platform, var6.requesterUsername, var6.requesterDisplayName))) {
            var2++;
         }
      }

      return var2;
   }

   private boolean isDuplicateInActiveOrPendingUnsafe(
      NativeAudioPlayer.NativeTrack var1, NativeAudioPlayer.NativeTrack var2, NativeAudioPlayer.NativeTrack var3
   ) {
      if (!isSameTrack(var1, var2) && !isSameTrack(var1, var3)) {
         for (QueuedSongRequest var5 : this.pendingRequests) {
            if (var5 != null && isSameTrack(var1, var5.track)) {
               return true;
            }
         }

         for (QueuedSongRequest var7 : this.pendingApprovals) {
            if (var7 != null && isSameTrack(var1, var7.track)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static boolean isSameTrack(NativeAudioPlayer.NativeTrack var0, NativeAudioPlayer.NativeTrack var1) {
      if (var0 == null || var1 == null) {
         return false;
      } else if (!var0.ytVideoId.isEmpty() && !var1.ytVideoId.isEmpty() && var0.ytVideoId.equalsIgnoreCase(var1.ytVideoId)) {
         return true;
      } else {
         String var2 = normalizeSongPart(var0.title);
         String var3 = normalizeSongPart(var1.title);
         if (!var2.isEmpty() && var2.equals(var3)) {
            String var4 = normalizeSongPart(var0.artist);
            String var5 = normalizeSongPart(var1.artist);
            return var4.isEmpty() || var5.isEmpty() || var4.equals(var5);
         } else {
            return false;
         }
      }
   }

   private static String normalizeSongPart(String var0) {
      return var0 == null ? "" : var0.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
   }

   private static int clampMaxQueue(int var0) {
      return Math.max(1, Math.min(50, var0));
   }

   private static int clampMaxPerUser(int var0) {
      return Math.max(1, Math.min(5, var0));
   }

   private static String buildUserKey(StreamPlatform var0, String var1, String var2) {
      String var3 = var1 != null && !var1.isEmpty() ? var1 : var2;
      return (var0 != null ? var0.name() : "YT") + ":" + var3.trim().toLowerCase(Locale.ROOT);
   }

   private static String formatHandle(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         return var0.startsWith("@") ? var0 : "@" + var0;
      } else {
         return "@viewer";
      }
   }

   private static String formatNumberCompact(long var0) {
      return String.format(Locale.US, "%,d", Math.max(0L, var0)).replace(',', '.');
   }

   private static String formatDurationShort(long var0) {
      long var2 = Math.max(1L, (var0 + 999L) / 1000L);
      long var4 = var2 / 60L;
      long var6 = var2 % 60L;
      return var4 > 0L ? var4 + "m " + var6 + "d" : var6 + "d";
   }
}
