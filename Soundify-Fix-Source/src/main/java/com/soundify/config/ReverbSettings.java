package com.soundify.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ReverbSettings {
   public ReverbSettings.Profile water;
   public ReverbSettings.Profile air;
   public float environmentInfluence;
   public Map<String, ReverbSettings.Material> materials;
   public float transitionSeconds;
   public float materialInfluence;
   public ReverbSettings.Quality quality = ReverbSettings.Quality.BALANCED;

   public ReverbSettings.Profile profile(boolean var1) {
      if (this.air == null) {
         this.air = new ReverbSettings.Profile();
      }

      if (this.water == null) {
         this.water = new ReverbSettings.Profile();
      }

      return var1 ? this.water : this.air;
   }

   public float materialInfluence() {
      return bounded(this.materialInfluence, 0.0F, 1.0F, 1.0F);
   }

   public static float bounded(float var0, float var1, float var2, float var3) {
      return Float.isFinite(var0) ? Math.max(var1, Math.min(var2, var0)) : var3;
   }

   public ReverbSettings.Material material(ReverbSettings.MaterialGroup var1) {
      if (this.materials == null) {
         this.materials = new LinkedHashMap<>();
      }

      ReverbSettings.Material var2 = this.materials.computeIfAbsent(var1.name(), var1x -> new ReverbSettings.Material(var1.reflection, var1.absorption));
      var2.reflection = bounded(var2.reflection, 0.0F, 1.0F, var1.reflection);
      var2.absorption = bounded(var2.absorption, 0.0F, 1.0F, var1.absorption);
      return var2;
   }

   public ReverbSettings() {
      this.environmentInfluence = 1.0F;
      this.materialInfluence = 1.0F;
      this.transitionSeconds = 0.6F;
      this.air = new ReverbSettings.Profile();
      this.water = new ReverbSettings.Profile();
      this.materials = new LinkedHashMap<>();
   }

   public ReverbSettings.Quality quality() {
      return this.quality == null ? ReverbSettings.Quality.BALANCED : this.quality;
   }

   public float environmentInfluence() {
      return bounded(this.environmentInfluence, 0.0F, 1.0F, 1.0F);
   }

   public float transitionSeconds() {
      return bounded(this.transitionSeconds, 0.05F, 3.0F, 0.6F);
   }

   public static final class Material {
      public float reflection;
      public float absorption;

      public Material(float var1, float var2) {
         this.reflection = var1;
         this.absorption = var2;
      }
   }

   public enum MaterialGroup {
      STONE("Stone", 0.85F, 0.18F),
      GLASS("Glass", 0.8F, 0.12F),
      METAL("Metal", 0.95F, 0.08F),
      SOFT("Wool / foliage", 0.12F, 0.9F),
      OTHER("Other materials", 0.5F, 0.4F),
      WOOD("Wood", 0.6F, 0.4F),
      EARTH("Earth / sand", 0.35F, 0.65F);

      public final float absorption;
      public final String label;
      public final float reflection;

      MaterialGroup(String nullxx, float nullxxx, float nullxxxx) {
         this.label = nullxx;
         this.reflection = nullxxx;
         this.absorption = nullxxxx;
      }
   }

   public enum Parameter {
      BASS("Bass level", 0.0F, 1.0F, 0.01F, 1.0F, 1.0F, ""),
      LF_DECAY("Bass decay ratio", 0.1F, 2.0F, 0.05F, 1.0F, 1.4F, "x"),
      BRIGHTNESS("Brightness", 0.01F, 1.0F, 0.01F, 0.8F, 0.16F, ""),
      LATE_GAIN("Late reflections", 0.0F, 4.0F, 0.05F, 1.3F, 1.5F, ""),
      DIFFUSION("Diffusion", 0.0F, 1.0F, 0.01F, 0.9F, 0.95F, ""),
      DECAY("Tail length", 0.1F, 20.0F, 0.1F, 2.8F, 2.2F, " s"),
      EARLY_DELAY("Reflection delay", 0.0F, 0.3F, 0.001F, 0.015F, 0.025F, " s"),
      EARLY_GAIN("Early reflections", 0.0F, 3.16F, 0.01F, 0.35F, 0.12F, ""),
      HF_DECAY("Treble decay ratio", 0.1F, 2.0F, 0.05F, 0.75F, 0.3F, "x"),
      GAIN("Reverb level", 0.0F, 1.0F, 0.01F, 0.32F, 0.25F, ""),
      DENSITY("Density", 0.0F, 1.0F, 0.01F, 0.85F, 0.95F, ""),
      LATE_DELAY("Tail delay", 0.0F, 0.1F, 0.001F, 0.025F, 0.04F, " s");

      public final String unit;
      public final float max;
      public final float airDefault;
      public final float step;
      public final String label;
      public final float min;
      public final float waterDefault;

      Parameter(String nullxx, float nullxxx, float nullxxxx, float nullxxxxx, float nullxxxxxx, float nullxxxxxxx, String nullxxxxxxxx) {
         this.label = nullxx;
         this.min = nullxxx;
         this.max = nullxxxx;
         this.step = nullxxxxx;
         this.airDefault = nullxxxxxx;
         this.waterDefault = nullxxxxxxx;
         this.unit = nullxxxxxxxx;
      }
   }

   public enum Preset {
      NATURAL,
      SPATIAL,
      CINEMATIC,
      CUSTOM;
   }

   public static final class Profile {
      public Map<String, Float> values;
      public ReverbSettings.Preset preset = ReverbSettings.Preset.SPATIAL;

      public void apply(ReverbSettings.Preset var1, boolean var2) {
         this.values = new LinkedHashMap<>();
         if (var1 == ReverbSettings.Preset.NATURAL || var1 == ReverbSettings.Preset.CINEMATIC) {
            boolean var3 = var1 == ReverbSettings.Preset.NATURAL;
            this.set(ReverbSettings.Parameter.GAIN, this.get(ReverbSettings.Parameter.GAIN, var2) * (var3 ? 0.65F : 1.4F), var2);
            this.set(ReverbSettings.Parameter.DECAY, this.get(ReverbSettings.Parameter.DECAY, var2) * (var3 ? 0.65F : 1.7F), var2);
            this.set(ReverbSettings.Parameter.LATE_GAIN, var3 ? 1.0F : 1.9F, var2);
         }

         this.preset = var1 != null && var1 != ReverbSettings.Preset.CUSTOM ? var1 : ReverbSettings.Preset.SPATIAL;
      }

      public float get(ReverbSettings.Parameter var1, boolean var2) {
         Float var3 = this.values == null ? null : this.values.get(var1.name());
         float var4 = var2 ? var1.waterDefault : var1.airDefault;
         return ReverbSettings.bounded(var3 == null ? var4 : var3, var1.min, var1.max, var4);
      }

      public void set(ReverbSettings.Parameter var1, float var2, boolean var3) {
         if (this.values == null) {
            this.values = new LinkedHashMap<>();
         }

         this.values.put(var1.name(), ReverbSettings.bounded(var2, var1.min, var1.max, var3 ? var1.waterDefault : var1.airDefault));
         this.preset = ReverbSettings.Preset.CUSTOM;
      }

      public Profile() {
         this.values = new LinkedHashMap<>();
      }
   }

   public enum Quality {
      LOW(12, 32, 10, 1),
      BALANCED(24, 48, 5, 3),
      HIGH(40, 64, 3, 6);

      public final int rays;
      public final int intervalTicks;
      public final int distance;
      public final int sourceChecks;

      Quality(int nullxx, int nullxxx, int nullxxxx, int nullxxxxx) {
         this.rays = nullxx;
         this.distance = nullxxx;
         this.intervalTicks = nullxxxx;
         this.sourceChecks = nullxxxxx;
      }
   }
}
