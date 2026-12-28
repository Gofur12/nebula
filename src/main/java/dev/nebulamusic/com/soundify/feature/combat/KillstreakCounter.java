package com.soundify.feature.combat;

public final class KillstreakCounter {
   private int tier;
   public static final int MAX_TIER = 5;
   private long lastKillTimeMs;

   public int recordKill(long var1, long var3) {
      long var5 = var1 - this.lastKillTimeMs;
      if (this.tier != 0 && var3 > 0L && var5 >= 0L && var5 < var3) {
         this.tier = Math.min(this.tier + 1, 5);
      } else {
         this.tier = 1;
      }

      this.lastKillTimeMs = var1;
      return this.tier;
   }

   public void reset() {
      this.tier = 0;
      this.lastKillTimeMs = 0L;
   }
}
