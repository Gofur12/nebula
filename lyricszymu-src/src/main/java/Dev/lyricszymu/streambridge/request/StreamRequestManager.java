package Dev.lyricszymu.streambridge.request;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.config.LZConfig;
import Dev.lyricszymu.media.NativeAudioPlayer;
import Dev.lyricszymu.media.NativeMusicHub;
import Dev.lyricszymu.render.TopBar;
import Dev.lyricszymu.streambridge.filtering.RequestBlacklistManager;
import Dev.lyricszymu.streambridge.pipeline.ChatMessagePipeline;
import Dev.lyricszymu.streambridge.pipeline.IncomingChatMessage;
import Dev.lyricszymu.streambridge.pipeline.PlatformRoleKind;
import Dev.lyricszymu.streambridge.pipeline.StreamPlatform;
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
   private final ChatMessagePipeline pipeline;
   private final RequestBlacklistManager requestBlacklist;
   private final CopyOnWriteArrayList<QueuedSongRequest> pendingRequests = new CopyOnWriteArrayList<>();
   private final ConcurrentHashMap<String, Long> userCooldownUntilMs = new ConcurrentHashMap<>();
   private final Set<String> knownFollowers = ConcurrentHashMap.newKeySet();
   private final Set<String> knownGifters = ConcurrentHashMap.newKeySet();
   private final Set<String> usersSearching = ConcurrentHashMap.newKeySet();
   private final AtomicInteger inFlightLookups = new AtomicInteger(0);
   private final Object queueLock = new Object();
   private final Map<String, Boolean> recentMessageIds = new LinkedHashMap<String, Boolean>(272, 0.75F, false) {
      @Override
      protected boolean removeEldestEntry(Entry<String, Boolean> var1) {
         return this.size() > 256;
      }
   };
   private volatile BiFunction<String, String, NativeAudioPlayer.NativeTrack> trackResolver = NativeMusicHub::resolveBestTrackForRequest;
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
            } else {
               this.recentMessageIds.put(var1, Boolean.TRUE);
               return true;
            }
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
         } else if (!this.markMessageProcessed(var1.id)) {
            return false;
         } else {
            LZConfig var3 = ConfigManager.get();
            if (var3 != null && var3.streamRequestEnabled) {
               long var4 = System.currentTimeMillis();
               String var6 = var1.displayName != null && !var1.displayName.isEmpty()
                  ? var1.displayName
                  : (var1.username != null && !var1.username.isEmpty() ? var1.username : "Viewer");
               String var7 = buildUserKey(var1.platform, var1.username, var6);
               RequestAccessMode var8 = var3.streamRequestAccess != null ? var3.streamRequestAccess : RequestAccessMode.ALL;
               boolean var9 = this.isKnownFollower(var1.platform, var1.username, var6);
               boolean var10 = this.isKnownGifter(var1.platform, var1.username, var6);
               if (!var8.isAllowed(var1.role, var1.amountNumeric, var9, var10)) {
                  this.emitFeedback(
                     new StreamHudFeedbackEvent(
                        StreamHudFeedbackEvent.FeedbackKind.REJECTED_PERMISSION,
                        var1.platform,
                        var6,
                        "",
                        "!sr khusus " + var8.label + " (" + formatHandle(var6) + ")",
                        var4
                     )
                  );
                  return false;
               } else {
                  String var11 = this.requestBlacklist != null ? this.requestBlacklist.findMatch(var2.query) : null;
                  if (var11 != null) {
                     this.emitBlacklistRejection(var1.platform, var6, var2.query, var11, "Stage 1", var4);
                     return false;
                  } else {
                     boolean var12 = var1.role == PlatformRoleKind.HOST || var1.role == PlatformRoleKind.MOD;
                     int var13 = Math.max(0, var3.streamRequestGlobalCooldownSec);
                     if (!var12 && var13 > 0) {
                        long var14 = this.globalCooldownUntilMs - var4;
                        if (var14 > 0L) {
                           long var24 = Math.max(1L, (var14 + 999L) / 1000L);
                           this.emitFeedback(
                              new StreamHudFeedbackEvent(
                                 StreamHudFeedbackEvent.FeedbackKind.REJECTED_COOLDOWN_GLOBAL,
                                 var1.platform,
                                 var6,
                                 "",
                                 "Global cooldown request (" + var24 + "d)",
                                 var4
                              )
                           );
                           return false;
                        }
                     }

                     int var21 = Math.max(0, var3.streamRequestUserCooldownSec);
                     if (!var12 && var21 > 0) {
                        Long var15 = this.userCooldownUntilMs.get(var7);
                        if (var15 != null && var15 > var4) {
                           long var23 = var15 - var4;
                           this.emitFeedback(
                              new StreamHudFeedbackEvent(
                                 StreamHudFeedbackEvent.FeedbackKind.REJECTED_COOLDOWN_USER,
                                 var1.platform,
                                 var6,
                                 "",
                                 formatHandle(var6) + " cooldown (" + formatDurationShort(var23) + ")",
                                 var4
                              )
                           );
                           return false;
                        }
                     }

                     if (!this.usersSearching.add(var7)) {
                        return false;
                     } else {
                        int var22 = clampMaxQueue(var3.streamRequestMaxQueue);
                        int var16 = clampMaxPerUser(var3.streamRequestMaxPerUser);
                        synchronized (this.queueLock) {
                           this.pruneStalePendingUnsafe();
                           if (!var12 && this.countPendingByUserUnsafe(var7) >= var16) {
                              this.usersSearching.remove(var7);
                              this.emitFeedback(
                                 new StreamHudFeedbackEvent(
                                    StreamHudFeedbackEvent.FeedbackKind.REJECTED_QUEUE_FULL,
                                    var1.platform,
                                    var6,
                                    "",
                                    "Batas antrean " + formatHandle(var6) + " penuh (maks " + var16 + " lagu)",
                                    var4
                                 )
                              );
                              return false;
                           }

                           int var18 = this.pendingRequests.size() + this.inFlightLookups.get();
                           if (var18 >= var22) {
                              this.usersSearching.remove(var7);
                              this.emitFeedback(
                                 new StreamHudFeedbackEvent(
                                    StreamHudFeedbackEvent.FeedbackKind.REJECTED_QUEUE_FULL,
                                    var1.platform,
                                    var6,
                                    "",
                                    "Antrean request penuh (maks " + var22 + " lagu)",
                                    var4
                                 )
                              );
                              return false;
                           }

                           this.inFlightLookups.incrementAndGet();
                           if (!var12) {
                              if (var13 > 0) {
                                 this.globalCooldownUntilMs = var4 + var13 * 1000L;
                              }

                              if (var21 > 0) {
                                 this.putUserCooldown(var7, var4 + var21 * 1000L, var4);
                              }
                           }
                        }

                        String var25 = var3.streamRequestSourcePriority != null ? var3.streamRequestSourcePriority : "YTMUSIC";
                        this.ensureLookupPool();
                        ExecutorService var26 = this.lookupPool;
                        if (var26 != null && !var26.isShutdown()) {
                           AtomicBoolean var19 = new AtomicBoolean(true);
                           var26.execute(() -> {
                              try {
                                 this.resolveAndEnqueue(var1, var2.query, var6, var7, var12, var22, var16, var25, var19);
                              } catch (Throwable var14x) {
                                 LyricsZymu.LOG.warn("[StreamRequest] Failed processing request '{}'", new Object[]{var2.query, var14x});
                              } finally {
                                 if (var19.compareAndSet(true, false)) {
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
                     }
                  }
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private void resolveAndEnqueue(
      IncomingChatMessage var1, String var2, String var3, String var4, boolean var5, int var6, int var7, String var8, AtomicBoolean var9
   ) {
      if (this.active) {
         NativeAudioPlayer.NativeTrack var10 = this.trackResolver.apply(var2, var8);
         long var11 = System.currentTimeMillis();
         if (var10 == null) {
            if (!var5) {
               this.userCooldownUntilMs.remove(var4);
            }

            this.emitFeedback(
               new StreamHudFeedbackEvent(StreamHudFeedbackEvent.FeedbackKind.NOT_FOUND, var1.platform, var3, "", "Lagu tidak ditemukan: " + var2, var11)
            );
         } else {
            String var13 = this.requestBlacklist != null ? this.requestBlacklist.findTrackMatch(var2, var10) : null;
            if (var13 != null) {
               if (!var5) {
                  this.userCooldownUntilMs.remove(var4);
               }

               String var35 = var10.title != null && !var10.title.isEmpty() ? var10.title : var2;
               this.emitBlacklistRejection(var1.platform, var3, var35, var13, "Stage 2", var11);
            } else {
               QueuedSongRequest var14 = new QueuedSongRequest(
                  "sr-" + UUID.randomUUID(), var2, var10, var1.username, var3, var1.platform, var1.role, var1.amountNumeric, var11
               );
               LZConfig var15 = ConfigManager.get();
               boolean var16 = var15 == null || var15.streamRequestAutoPlay;
               boolean var17 = false;
               synchronized (this.queueLock) {
                  if (var9 != null && var9.compareAndSet(true, false)) {
                     this.inFlightLookups.decrementAndGet();
                  }

                  if (!this.active) {
                     return;
                  }

                  this.pruneStalePendingUnsafe();
                  NativeAudioPlayer var19 = NativeAudioPlayer.get();
                  boolean var20 = NativeMusicHub.isResolvingPlayback();
                  boolean var21 = var19.isActive()
                     && !var19.isPlaying()
                     && !var19.isBuffering()
                     && !var19.isResolvingAudio()
                     && var19.statusMessage().startsWith("Selesai:");
                  boolean var22 = !this.playbackDispatchInFlight && !var20 && (!var19.isActive() || var21);
                  NativeAudioPlayer.NativeTrack var23 = !var21 && var19.isActive() ? var19.activeTrack() : null;
                  NativeAudioPlayer.NativeTrack var24 = !var21 && this.currentRequest != null ? this.currentRequest.track : null;
                  if (this.isDuplicateInActiveOrPendingUnsafe(var10, var23, var24)) {
                     if (!var5) {
                        this.userCooldownUntilMs.remove(var4);
                     }

                     LyricsZymu.LOG.info("[StreamRequest] Abaikan request duplikat '{}' dari {}", var10.title, var3);
                     this.emitFeedback(
                        new StreamHudFeedbackEvent(
                           StreamHudFeedbackEvent.FeedbackKind.REJECTED_DUPLICATE,
                           var1.platform,
                           var3,
                           var10.title,
                           "Lagu sudah ada di antrean: " + var10.title,
                           var11
                        )
                     );
                     return;
                  }

                  if (var16 && var22 && this.pendingRequests.isEmpty()) {
                     var17 = true;
                     this.playbackDispatchInFlight = true;
                     this.setCurrentRequestMetadata(var14, var10);
                  } else {
                     if (!var5 && this.countPendingByUserUnsafe(var4) >= var7) {
                        this.userCooldownUntilMs.remove(var4);
                        this.emitFeedback(
                           new StreamHudFeedbackEvent(
                              StreamHudFeedbackEvent.FeedbackKind.REJECTED_QUEUE_FULL,
                              var1.platform,
                              var3,
                              var10.title,
                              "Batas antrean " + formatHandle(var3) + " penuh (maks " + var7 + " lagu)",
                              var11
                           )
                        );
                        return;
                     }

                     if (this.pendingRequests.size() >= var6) {
                        if (!var5) {
                           this.userCooldownUntilMs.remove(var4);
                        }

                        this.emitFeedback(
                           new StreamHudFeedbackEvent(
                              StreamHudFeedbackEvent.FeedbackKind.REJECTED_QUEUE_FULL,
                              var1.platform,
                              var3,
                              var10.title,
                              "Antrean request penuh (maks " + var6 + " lagu)",
                              var11
                           )
                        );
                        return;
                     }

                     boolean var25 = var14.role == PlatformRoleKind.DONOR || var14.donationAmount > 0.0;
                     if (!var25) {
                        this.pendingRequests.add(var14);
                     } else {
                        int var26 = this.pendingRequests.size();

                        for (int var27 = 0; var27 < this.pendingRequests.size(); var27++) {
                           QueuedSongRequest var28 = this.pendingRequests.get(var27);
                           if (var28 != null && var28.role != PlatformRoleKind.DONOR && var28.donationAmount <= 0.0) {
                              var26 = var27;
                              break;
                           }
                        }

                        this.pendingRequests.add(var26, var14);
                     }
                  }
               }

               if (var17) {
                  try {
                     this.trackPlayer.accept(var10);
                  } finally {
                     this.playbackDispatchInFlight = false;
                  }

                  this.emitFeedback(
                     new StreamHudFeedbackEvent(
                        StreamHudFeedbackEvent.FeedbackKind.NOW_PLAYING,
                        var1.platform,
                        var3,
                        var10.title,
                        "\u266a Memutar " + var10.title + " (Req: " + var14.requesterHandle() + ")",
                        var11
                     )
                  );
               } else {
                  this.emitFeedback(
                     new StreamHudFeedbackEvent(
                        StreamHudFeedbackEvent.FeedbackKind.QUEUED,
                        var1.platform,
                        var3,
                        var10.title,
                        "\u266a " + var10.title + " ditambahkan oleh " + var14.requesterHandle(),
                        var11
                     )
                  );
               }
            }
         }
      }
   }

   public boolean onPlayerTrackCompleted(NativeAudioPlayer.NativeTrack var1) {
      if (!this.active) {
         return false;
      } else {
         LZConfig var2 = ConfigManager.get();
         boolean var3 = var2 == null || var2.streamRequestAutoPlay;
         Object var4 = null;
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

            this.pruneStalePendingUnsafe();
            if (!var3 || this.pendingRequests.isEmpty()) {
               this.clearCurrentRequestMetadata();
               this.lastObservedTrack = null;
               return false;
            }

            var4 = this.pendingRequests.remove(0);
            this.playbackDispatchInFlight = true;
            this.setCurrentRequestMetadata((QueuedSongRequest)var4, ((QueuedSongRequest)var4).track);
         }

         try {
            this.trackPlayer.accept(((QueuedSongRequest)var4).track);
         } finally {
            this.playbackDispatchInFlight = false;
         }

         this.emitFeedback(
            new StreamHudFeedbackEvent(
               StreamHudFeedbackEvent.FeedbackKind.NOW_PLAYING,
               ((QueuedSongRequest)var4).platform,
               ((QueuedSongRequest)var4).requesterDisplayName,
               ((QueuedSongRequest)var4).track.title,
               "\u266a Memutar " + ((QueuedSongRequest)var4).track.title + " (Req: " + ((QueuedSongRequest)var4).requesterHandle() + ")",
               System.currentTimeMillis()
            )
         );
         return true;
      }
   }

   public boolean startNextPendingIfIdle() {
      if (!this.active) {
         return false;
      } else {
         LZConfig var1 = ConfigManager.get();
         if (var1 != null && !var1.streamRequestAutoPlay) {
            return false;
         } else {
            NativeAudioPlayer var2 = NativeAudioPlayer.get();
            boolean var3 = var2.isActive()
               && !var2.isPlaying()
               && !var2.isBuffering()
               && !var2.isResolvingAudio()
               && var2.statusMessage().startsWith("Selesai:");
            return !this.playbackDispatchInFlight && !NativeMusicHub.isResolvingPlayback() && (!var2.isActive() || var3)
               ? this.playNextPendingRequest()
               : false;
         }
      }
   }

   public boolean playNextPendingRequest() {
      if (!this.active) {
         return false;
      } else {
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
            this.playbackDispatchInFlight = true;
            this.setCurrentRequestMetadata(var1, var1.track);
         }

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
               "\u266a Memutar " + var1.track.title + " (Req: " + var1.requesterHandle() + ")",
               System.currentTimeMillis()
            )
         );
         return true;
      }
   }

   public void tickPlaybackSync() {
      if (this.active) {
         NativeAudioPlayer var1 = NativeAudioPlayer.get();
         NativeAudioPlayer.NativeTrack var2 = var1.activeTrack();
         boolean var3 = var1.isActive() && !var1.isPlaying() && !var1.isBuffering() && !var1.isResolvingAudio() && var1.statusMessage().startsWith("Selesai:");
         boolean var4 = !this.playbackDispatchInFlight && !NativeMusicHub.isResolvingPlayback() && (!var1.isActive() || var2 == null) || var3;
         if (var4) {
            if (var3 && !this.playbackDispatchInFlight) {
               LZConfig var15 = ConfigManager.get();
               boolean var17 = var15 == null || var15.streamRequestAutoPlay;
               if (var17 && !this.pendingRequests.isEmpty() && this.playNextPendingRequest()) {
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
                  String var18 = var2.key();

                  for (QueuedSongRequest var11 : this.pendingRequests) {
                     if (var11.trackKey().equals(var18)) {
                        var8 = var11;
                        break;
                     }
                  }
               }

               if (var8 != null) {
                  this.pendingRequests.remove(var8);
                  this.setCurrentRequestMetadata(var8, var2);
                  var5 = var8;
               } else {
                  this.clearCurrentRequestMetadata();
               }

               this.pruneStalePendingUnsafe();
            }

            if (var5 != null) {
               this.emitFeedback(
                  new StreamHudFeedbackEvent(
                     StreamHudFeedbackEvent.FeedbackKind.NOW_PLAYING,
                     var5.platform,
                     var5.requesterDisplayName,
                     var2.title,
                     "\u266a Memutar " + var2.title + " (Req: " + var5.requesterHandle() + ")",
                     System.currentTimeMillis()
                  )
               );
            }
         }
      }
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
   }

   private void setCurrentRequestMetadata(QueuedSongRequest var1, NativeAudioPlayer.NativeTrack var2) {
      this.currentRequest = var1;
      this.currentRequesterName = var1.requesterDisplayName;
      this.currentRequesterPlatform = var1.platform;
      this.currentRequestedTrackKey = var2 != null ? var2.key() : var1.trackKey();
      this.lastObservedTrack = var2;
   }

   private void clearCurrentRequestMetadata() {
      this.currentRequest = null;
      this.currentRequesterName = "";
      this.currentRequesterPlatform = null;
      this.currentRequestedTrackKey = "";
   }

   private void emitBlacklistRejection(StreamPlatform var1, String var2, String var3, String var4, String var5, long var6) {
      String var8 = "Request ditolak: masuk blacklist";
      this.lastBlacklistStatus = var8 + " (" + var4 + " \u00b7 " + formatHandle(var2) + ")";
      this.lastBlacklistStatusMs = var6;
      LyricsZymu.LOG.info("[StreamRequest] {} blocked ({}): requester='{}', target='{}', keyword='{}'", new Object[]{var8, var5, var2, var3, var4});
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
            } else {
               this.pendingRequests.remove(var2);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public void skipCurrentRequest() {
      if (!this.playNextPendingRequest()) {
         NativeAudioPlayer var1 = NativeAudioPlayer.get();
         if (var1.isActive()) {
            if (var1.queue().size() > 1) {
               var1.next();
            } else {
               var1.stop();
            }
         }

         this.tickPlaybackSync();
      }
   }

   public void clearQueue() {
      synchronized (this.queueLock) {
         this.pendingRequests.clear();
         this.clearCurrentRequestMetadata();
         this.lastObservedTrack = null;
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
      recordKnownUser(this.knownGifters, var1, var2, var3);
   }

   private boolean isKnownFollower(StreamPlatform var1, String var2, String var3) {
      return containsKnownUser(this.knownFollowers, var1, var2, var3);
   }

   private boolean isKnownGifter(StreamPlatform var1, String var2, String var3) {
      return containsKnownUser(this.knownGifters, var1, var2, var3);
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

   private static String formatDurationShort(long var0) {
      long var2 = Math.max(1L, (var0 + 999L) / 1000L);
      long var4 = var2 / 60L;
      long var6 = var2 % 60L;
      return var4 > 0L ? var4 + "m " + var6 + "d" : var6 + "d";
   }
}
