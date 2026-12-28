package com.soundify.feature.gui.typing;

final class IntervalGate {
   private final long intervalNs;
   private long lastAcquireNs;

   IntervalGate(long var1) {
      this.intervalNs = var1;
   }

   boolean tryAcquire() {
      long var1 = System.nanoTime();
      if (var1 - this.lastAcquireNs < this.intervalNs) {
         return false;
      }

      this.lastAcquireNs = var1;
      return true;
   }
}
