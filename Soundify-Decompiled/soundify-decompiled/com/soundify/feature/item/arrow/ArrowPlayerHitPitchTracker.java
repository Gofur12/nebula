package com.soundify.feature.item.arrow;

import com.soundify.config.SoundifyConfig;
import java.lang.ref.WeakReference;
import net.minecraft.class_638;

public final class ArrowPlayerHitPitchTracker {
   static final float MIN_PITCH = 1.0F;
   private static final ArrowPlayerHitPitchTracker INSTANCE = new ArrowPlayerHitPitchTracker();
   private long lastHitMillis;
   static final float MAX_PITCH = 2.0F;
   static final long RESET_DELAY_MILLIS = 5000L;
   private float nextPitch = 1.0F;
   static final float PITCH_INCREMENT = 0.1F;
   private WeakReference<Object> activeSession = new WeakReference<>(null);

   void resetForSession(Object var1) {
      if (this.activeSession.get() != var1) {
         this.reset();
         this.activeSession = new WeakReference<>(var1);
      }
   }

   public static ArrowPlayerHitPitchTracker getInstance() {
      return INSTANCE;
   }

   float nextPitchAt(long var1) {
      if (this.lastHitMillis == 0L || var1 - this.lastHitMillis > 5000L) {
         this.nextPitch = 1.0F;
      }

      float var3 = this.nextPitch;
      this.nextPitch = Math.min(this.nextPitch + 0.1F, 2.0F);
      this.lastHitMillis = var1;
      return var3;
   }

   public float nextPitch(class_638 var1) {
      this.resetForSession(var1);
      return SoundifyConfig.get().mapCodePitch("arrow_hit_player", this.nextPitchAt(System.currentTimeMillis()), 1.0F, 2.0F);
   }

   void reset() {
      this.nextPitch = 1.0F;
      this.lastHitMillis = 0L;
   }
}
