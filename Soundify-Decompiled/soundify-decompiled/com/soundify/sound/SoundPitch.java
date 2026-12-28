package com.soundify.sound;

import com.soundify.config.SoundifyCodePitchDefaults;
import com.soundify.config.SoundifyConfig;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_5819;

public final class SoundPitch {
   private final float min;
   private final String soundId;
   private final float max;

   public SoundPitch(float var1, float var2) {
      this(null, var1, var2);
   }

   private float nextRaw(class_5819 var1) {
      return this.min + var1.method_43057() * this.range();
   }

   public SoundPitch(String var1) {
      SoundifyConfig.PitchRange var2 = SoundifyCodePitchDefaults.randomRange(var1);
      if (var2 == null) {
         throw new IllegalArgumentException("No random code pitch profile for sound: " + var1);
      }

      this.soundId = SoundifyConfig.storageKeyForInternalUse(var1);
      this.min = var2.min;
      this.max = var2.max;
   }

   private SoundPitch(String var1, float var2, float var3) {
      this.soundId = var1;
      if (var3 < var2) {
         throw new IllegalArgumentException("max pitch must be greater than or equal to min pitch");
      }

      this.min = var2;
      this.max = var3;
   }

   public float nextForSound(String var1, class_5819 var2) {
      return this.applyForSound(var1, this.nextRaw(var2));
   }

   public float applyForSound(String var1, float var2) {
      return this.soundId != null ? var2 : SoundifyConfig.get().mapCodePitchOverride(var1, var2, this.min, this.max);
   }

   public float next() {
      return this.soundId != null ? SoundifyConfig.get().sampleCodePitch(this.soundId) : this.min + ThreadLocalRandom.current().nextFloat() * this.range();
   }

   private float range() {
      return this.max - this.min;
   }

   public float next(Random var1) {
      return this.soundId != null ? SoundifyConfig.get().sampleCodePitch(this.soundId, var1) : this.min + var1.nextFloat() * this.range();
   }

   public float next(class_5819 var1) {
      return this.soundId != null ? SoundifyConfig.get().sampleCodePitch(this.soundId, var1) : this.min + var1.method_43057() * this.range();
   }
}
