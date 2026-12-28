package com.soundify.feature.item.arrow;

import com.soundify.client.performance.SoundifyPerformanceMetrics;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Queue;
import net.minecraft.class_310;
import net.minecraft.class_638;

public final class ArrowPlayerHitSoundTracker {
   static final int UNKNOWN_TARGET_ID = -1;
   private static final int UNKNOWN_PROJECTILE_ID = -1;
   private final Map<ArrowPlayerHitSoundTracker.ImpactKey, Long> recordedImpacts;
   private final Queue<ArrowPlayerHitSoundTracker.PendingSound> pendingSounds;
   static final int MAX_RECORDED_IMPACTS = 128;
   private WeakReference<Object> activeSession;
   private static final ArrowPlayerHitSoundTracker INSTANCE = new ArrowPlayerHitSoundTracker();
   static final long KILL_CONFIRMATION_DELAY_MILLIS = 1L;
   static final int MAX_TRACKED_HITS = 64;
   private final Queue<ArrowPlayerHitSoundTracker.TrackedHit> trackedHits = new ArrayDeque<>();
   static final int MAX_SOUNDS_PER_TICK = 8;
   private final Map<Integer, Long> recentPlayerKills;
   static final int NO_PENDING_TARGET_ID = Integer.MIN_VALUE;
   private static final long TRACKING_TIMEOUT_MILLIS = 2500L;
   static final int MAX_PENDING_SOUNDS = 64;
   static final int MAX_RECENT_PLAYER_KILLS = 64;

   void recordLocalPlayerHitAt(int var1, int var2, long var3) {
      this.cleanUp(var3);
      if (var1 != -1) {
         ArrowPlayerHitSoundTracker.ImpactKey var5 = new ArrowPlayerHitSoundTracker.ImpactKey(var1, var2);
         if (this.recordedImpacts.putIfAbsent(var5, var3) != null) {
            return;
         }

         trimOldest(this.recordedImpacts, 128);
      }

      for (ArrowPlayerHitSoundTracker.PendingSound var6 : this.pendingSounds) {
         if (var6.targetEntityId == -1) {
            var6.targetEntityId = var2;
            return;
         }
      }

      trimOldest(this.trackedHits, 63);
      this.trackedHits.add(new ArrowPlayerHitSoundTracker.TrackedHit(var1, var2, var3));
      this.recordQueueSizes();
   }

   void resetForSession(Object var1) {
      if (this.activeSession.get() != var1) {
         this.reset();
         this.activeSession = new WeakReference<>(var1);
      }
   }

   private void cleanUp(long var1) {
      this.trackedHits.removeIf(var2 -> var1 - var2.time > 2500L);
      this.pendingSounds.removeIf(var2 -> var1 - var2.time > 2500L);
      this.recordedImpacts.entrySet().removeIf(var2 -> var1 - var2.getValue() > 2500L);
      this.recentPlayerKills.entrySet().removeIf(var2 -> var1 - var2.getValue() > 2500L);
   }

   int nextPlayableTargetAt(long var1) {
      this.cleanUp(var1);

      while (!this.pendingSounds.isEmpty()) {
         ArrowPlayerHitSoundTracker.PendingSound var3 = this.pendingSounds.peek();
         if (var1 - var3.time < 1L) {
            return Integer.MIN_VALUE;
         }

         this.pendingSounds.poll();
         if (!this.isSuppressedByPlayerKill(var3)) {
            return var3.targetEntityId;
         }
      }

      return Integer.MIN_VALUE;
   }

   void queueServerConfirmedHitAt(long var1) {
      this.cleanUp(var1);
      ArrowPlayerHitSoundTracker.TrackedHit var3 = this.trackedHits.poll();
      int var4 = var3 == null ? -1 : var3.targetEntityId;
      trimOldest(this.pendingSounds, 63);
      this.pendingSounds.add(new ArrowPlayerHitSoundTracker.PendingSound(var4, var1));
      this.recordQueueSizes();
   }

   public void recordLocalPlayerHit(class_638 var1, int var2, int var3) {
      this.resetForSession(var1);
      this.recordLocalPlayerHitAt(var2, var3, System.currentTimeMillis());
   }

   void suppressForPlayerKillAt(int var1, long var2) {
      this.cleanUp(var2);
      this.recentPlayerKills.put(var1, var2);
      trimOldest(this.recentPlayerKills, 64);
      this.recordQueueSizes();
   }

   public static ArrowPlayerHitSoundTracker getInstance() {
      return INSTANCE;
   }

   public void queueServerConfirmedHit(class_638 var1) {
      this.resetForSession(var1);
      this.queueServerConfirmedHitAt(System.currentTimeMillis());
   }

   public ArrowPlayerHitSoundTracker() {
      this.pendingSounds = new ArrayDeque<>();
      this.recordedImpacts = new LinkedHashMap<>();
      this.recentPlayerKills = new LinkedHashMap<>();
      this.activeSession = new WeakReference<>(null);
   }

   private void recordQueueSizes() {
      SoundifyPerformanceMetrics.recordQueueSize("arrow.trackedHits", this.trackedHits.size());
      SoundifyPerformanceMetrics.recordQueueSize("arrow.pendingSounds", this.pendingSounds.size());
      SoundifyPerformanceMetrics.recordQueueSize("arrow.recordedImpacts", this.recordedImpacts.size());
      SoundifyPerformanceMetrics.recordQueueSize("arrow.recentPlayerKills", this.recentPlayerKills.size());
   }

   public void onClientTick(class_310 var1) {
      if (var1.field_1687 != null && var1.field_1724 != null) {
         this.resetForSession(var1.field_1687);
         long var2 = System.currentTimeMillis();
         int var5 = 0;
         this.recordQueueSizes();

         while (var5 < 8 && this.nextPlayableTargetAt(var2) != Integer.MIN_VALUE) {
            SoundPlayback.playOnPlayerConfigured(
               var1.field_1724, SoundTriggers.get("arrow_hit_player"), 1.0F, ArrowPlayerHitPitchTracker.getInstance().nextPitch(var1.field_1687)
            );
            var5++;
         }
      } else {
         this.reset();
      }
   }

   void reset() {
      this.trackedHits.clear();
      this.pendingSounds.clear();
      this.recordedImpacts.clear();
      this.recentPlayerKills.clear();
      this.recordQueueSizes();
   }

   void recordLocalPlayerHitAt(int var1, long var2) {
      this.recordLocalPlayerHitAt(-1, var1, var2);
   }

   private static <T> void trimOldest(Queue<T> var0, int var1) {
      while (var0.size() > var1) {
         var0.poll();
      }
   }

   public void suppressForPlayerKill(class_638 var1, int var2) {
      this.resetForSession(var1);
      this.suppressForPlayerKillAt(var2, System.currentTimeMillis());
   }

   private static <K, V> void trimOldest(Map<K, V> var0, int var1) {
      while (var0.size() > var1) {
         var0.remove(var0.keySet().iterator().next());
      }
   }

   private boolean isSuppressedByPlayerKill(ArrowPlayerHitSoundTracker.PendingSound var1) {
      return this.recentPlayerKills.containsKey(var1.targetEntityId);
   }

   private record ImpactKey(int projectileId, int targetEntityId) {
   }

   private static final class PendingSound {
      private final long time;
      private int targetEntityId;

      private PendingSound(int var1, long var2) {
         this.targetEntityId = var1;
         this.time = var2;
      }
   }

   private static final class TrackedHit {
      private final int projectileId;
      private final int targetEntityId;
      private final long time;

      private TrackedHit(int var1, int var2, long var3) {
         this.projectileId = var1;
         this.targetEntityId = var2;
         this.time = var3;
      }
   }
}
