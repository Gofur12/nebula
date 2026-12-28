package com.soundify.feature.combat;

final class AttackTracker {
   private AttackTracker() {
   }

   static final class State {
      boolean trackDeath;
      boolean hasInitialVitals;
      boolean usedSpear;
      boolean sawTargetAlive;
      boolean playedImpactSound;
      boolean usedMace;
      float initialHealth;
      long time;
      boolean targetWasPlayer;
      long damageConfirmedTime;
      boolean wasCritical;
      float initialAbsorption;

      State(long var1, boolean var3, boolean var4, boolean var5, boolean var6, float var7, float var8, boolean var9) {
         this.time = var1;
         this.wasCritical = var3;
         this.usedMace = var4;
         this.trackDeath = var5;
         this.targetWasPlayer = var6;
         this.sawTargetAlive = true;
         this.playedImpactSound = false;
         this.damageConfirmedTime = 0L;
         this.initialHealth = var7;
         this.initialAbsorption = var8;
         this.hasInitialVitals = var9;
      }
   }
}
