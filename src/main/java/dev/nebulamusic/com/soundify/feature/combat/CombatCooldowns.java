package com.soundify.feature.combat;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

final class CombatCooldowns {
   private static final long DEATH_SOUND_COOLDOWN = 2000L;
   private final Map<Integer, Long> death;
   private static final long CLEANUP_INTERVAL = 1000L;
   private static final long KNOCKBACK_COOLDOWN = 500L;
   private final Map<Integer, Long> knockback = new HashMap<>();
   private long nextCleanup;

   boolean tryDeath(int var1, long var2) {
      if (!this.canTrackDeath(var1, var2)) {
         return false;
      }

      this.death.put(var1, var2);
      return true;
   }

   CombatCooldowns() {
      this.death = new HashMap<>();
   }

   boolean canTrackDeath(int var1, long var2) {
      Long var4 = this.death.get(var1);
      return var4 == null || var2 - var4 > 2000L;
   }

   void clear() {
      this.knockback.clear();
      this.death.clear();
   }

   boolean tryKnockback(int var1, long var2) {
      Long var4 = this.knockback.get(var1);
      if (var4 != null && var2 - var4 <= 500L) {
         return false;
      }

      this.knockback.put(var1, var2);
      return true;
   }

   boolean isEmpty() {
      return this.knockback.isEmpty() && this.death.isEmpty();
   }

   private static void removeOlderThan(Map<Integer, Long> var0, long var1, long var3) {
      Iterator var5 = var0.entrySet().iterator();

      while (var5.hasNext()) {
         if (var1 - (Long)((Entry)var5.next()).getValue() > var3) {
            var5.remove();
         }
      }
   }

   void cleanup(long var1) {
      if (var1 >= this.nextCleanup) {
         this.nextCleanup = var1 + 1000L;
         removeOlderThan(this.knockback, var1, 1000L);
         removeOlderThan(this.death, var1, 4000L);
      }
   }
}
