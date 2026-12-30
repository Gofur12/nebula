package com.soundify.sound.audio;

import com.soundify.config.ReverbSettings;

public final class ReverbAcoustics {
   private static float limit(float var0, float var1, float var2) {
      return ReverbSettings.bounded(var0, var1, var2, var1);
   }

   public static ReverbAcoustics.Frame create(ReverbSettings var0, ReverbAcoustics.Environment var1, float var2) {
      float var3 = mix(0.7F, var1.reflection(), var0.materialInfluence());
      float var4 = mix(0.65F, var1.amount(), var0.environmentInfluence());
      return new ReverbAcoustics.Frame(parameters(var0, var1, false), parameters(var0, var1, true), clamp(var4 * var3), clamp(var2));
   }

   private ReverbAcoustics() {
   }

   private static float mix(float var0, float var1, float var2) {
      return Math.abs(var0 - var1) < 1.0E-4F ? var1 : var0 + (var1 - var0) * clamp(var2);
   }

   public static float clamp(float var0) {
      return limit(var0, 0.0F, 1.0F);
   }

   public static ReverbAcoustics.Parameters parameters(ReverbSettings var0, ReverbAcoustics.Environment var1, boolean var2) {
      ReverbSettings.Profile var3 = var0.profile(var2);
      float var4 = var0.environmentInfluence();
      float var5 = mix(0.5F, var1.size(), var4 * (var2 ? 0.35F : 1.0F));
      float var6 = mix(0.25F, var1.absorption(), var0.materialInfluence());
      float var7 = mix(0.7F, var1.reflection(), var0.materialInfluence());
      float var8 = (0.25F + var5 * 1.5F) * (0.5F + var7 * 0.7F);
      return new ReverbAcoustics.Parameters(
         var3.get(ReverbSettings.Parameter.DENSITY, var2),
         var3.get(ReverbSettings.Parameter.DIFFUSION, var2),
         var3.get(ReverbSettings.Parameter.GAIN, var2),
         limit(var3.get(ReverbSettings.Parameter.BRIGHTNESS, var2) * (1.1F - var6 * 0.65F), 0.0F, 1.0F),
         var3.get(ReverbSettings.Parameter.BASS, var2),
         limit(var3.get(ReverbSettings.Parameter.DECAY, var2) * var8, 0.1F, 20.0F),
         limit(var3.get(ReverbSettings.Parameter.HF_DECAY, var2) * (1.1F - var6 * 0.6F), 0.1F, 2.0F),
         var3.get(ReverbSettings.Parameter.LF_DECAY, var2),
         limit(var3.get(ReverbSettings.Parameter.EARLY_GAIN, var2) * (0.4F + var7 * 0.8F), 0.0F, 3.16F),
         limit(var3.get(ReverbSettings.Parameter.EARLY_DELAY, var2) * (0.3F + var5 * 2.0F), 0.0F, 0.3F),
         var3.get(ReverbSettings.Parameter.LATE_GAIN, var2),
         limit(var3.get(ReverbSettings.Parameter.LATE_DELAY, var2) * (0.4F + var5 * 1.8F), 0.0F, 0.1F)
      );
   }

   public static float smoothing(float var0, float var1) {
      return 1.0F - (float)Math.exp(-Math.max(0.0F, var0) / Math.max(0.05F, var1));
   }

   public record Environment(float amount, float size, float reflection, float absorption) {
      public static final ReverbAcoustics.Environment OPEN = new ReverbAcoustics.Environment(0.0F, 0.0F, 0.5F, 0.4F);

      public static ReverbAcoustics.Environment measured(int var0, int var1, int var2, float var3, float var4, float var5) {
         if (var1 != 0 && var0 > 0) {
            float var6 = ReverbAcoustics.clamp(((float)var2 / var0 - 0.08F) / 0.65F);
            var6 = var6 * var6 * (3.0F - 2.0F * var6);
            return new ReverbAcoustics.Environment(
               var6, ReverbAcoustics.clamp(var3 / var1 / 24.0F), ReverbAcoustics.clamp(var4 / var1), ReverbAcoustics.clamp(var5 / var1)
            );
         } else {
            return OPEN;
         }
      }
   }

   public record Frame(ReverbAcoustics.Parameters air, ReverbAcoustics.Parameters water, float amount, float submersion) {
      public static final ReverbAcoustics.Frame DEFAULT = ReverbAcoustics.create(new ReverbSettings(), ReverbAcoustics.Environment.OPEN, 0.0F);

      public ReverbAcoustics.Frame blend(ReverbAcoustics.Frame var1, float var2) {
         return new ReverbAcoustics.Frame(
            this.air.blend(var1.air, var2),
            this.water.blend(var1.water, var2),
            ReverbAcoustics.mix(this.amount, var1.amount, var2),
            ReverbAcoustics.mix(this.submersion, var1.submersion, var2)
         );
      }
   }

   public record Parameters(
      float density,
      float diffusion,
      float gain,
      float brightness,
      float bass,
      float decay,
      float hfDecay,
      float lfDecay,
      float earlyGain,
      float earlyDelay,
      float lateGain,
      float lateDelay
   ) {
      public ReverbAcoustics.Parameters blend(ReverbAcoustics.Parameters var1, float var2) {
         return new ReverbAcoustics.Parameters(
            ReverbAcoustics.mix(this.density, var1.density, var2),
            ReverbAcoustics.mix(this.diffusion, var1.diffusion, var2),
            ReverbAcoustics.mix(this.gain, var1.gain, var2),
            ReverbAcoustics.mix(this.brightness, var1.brightness, var2),
            ReverbAcoustics.mix(this.bass, var1.bass, var2),
            ReverbAcoustics.mix(this.decay, var1.decay, var2),
            ReverbAcoustics.mix(this.hfDecay, var1.hfDecay, var2),
            ReverbAcoustics.mix(this.lfDecay, var1.lfDecay, var2),
            ReverbAcoustics.mix(this.earlyGain, var1.earlyGain, var2),
            ReverbAcoustics.mix(this.earlyDelay, var1.earlyDelay, var2),
            ReverbAcoustics.mix(this.lateGain, var1.lateGain, var2),
            ReverbAcoustics.mix(this.lateDelay, var1.lateDelay, var2)
         );
      }
   }
}
