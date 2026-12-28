package com.soundify.sound.audio;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.EXTEfx;

public final class UnderwaterAudioEffect {
   private static int lowPassFilter;
   private static boolean initialized;
   private static final Map<Integer, Integer> sourceFilters = new HashMap<>();
   private static final float LOWPASS_GAIN = 0.88F;
   private static final float MIN_ACTIVE_AMOUNT = 0.001F;
   private static boolean unavailable;
   private static final Map<Integer, Float> sourceAmounts = new HashMap<>();
   private static final float LOWPASS_GAIN_HIGH_FREQUENCY = 0.08F;
   private static float lastLowPassAmount = -1.0F;

   public static void reset() {
      for (int var1 : sourceFilters.keySet()) {
         try {
            AL10.alSourcei(var1, 131077, 0);
            AL10.alGetError();
         } catch (Throwable var4) {
         }
      }

      if (lowPassFilter != 0) {
         try {
            EXTEfx.alDeleteFilters(lowPassFilter);
         } catch (Throwable var3) {
         }
      }

      lowPassFilter = 0;
      sourceFilters.clear();
      sourceAmounts.clear();
      initialized = false;
      unavailable = false;
      lastLowPassAmount = -1.0F;
   }

   private static boolean ensureLowPassFilter() {
      if (unavailable) {
         return false;
      }

      if (initialized) {
         return lowPassFilter != 0;
      }

      initialized = true;

      try {
         lowPassFilter = EXTEfx.alGenFilters();
         if (AL10.alGetError() == 0 && lowPassFilter != 0) {
            EXTEfx.alFilteri(lowPassFilter, 32769, 1);
            EXTEfx.alFilterf(lowPassFilter, 1, 0.88F);
            EXTEfx.alFilterf(lowPassFilter, 2, 0.08F);
            if (AL10.alGetError() != 0) {
               EXTEfx.alDeleteFilters(lowPassFilter);
               lowPassFilter = 0;
               unavailable = true;
               return false;
            } else {
               return true;
            }
         } else {
            unavailable = true;
            lowPassFilter = 0;
            return false;
         }
      } catch (Throwable var1) {
         lowPassFilter = 0;
         unavailable = true;
         return false;
      }
   }

   public static void clearSource(int var0) {
      sourceAmounts.remove(var0);
      Integer var1 = sourceFilters.remove(var0);
      if (var1 != null && var1 != 0) {
         if (!unavailable) {
            AL10.alSourcei(var0, 131077, 0);
            if (AL10.alGetError() != 0) {
               unavailable = true;
            }
         }
      }
   }

   private UnderwaterAudioEffect() {
   }

   public static boolean isListenerUnderwater() {
      class_310 var0 = class_310.method_1551();
      return var0.field_1724 != null && var0.field_1724.method_5777(class_3486.field_15517);
   }

   public static int applyToSource(int var0, float var1) {
      if (unavailable) {
         return 0;
      }

      if (var1 <= 0.001F) {
         Integer var5 = sourceFilters.get(var0);
         if (var5 != null && var5 == 0) {
            return 0;
         }

         AL10.alSourcei(var0, 131077, 0);
         if (AL10.alGetError() != 0) {
            unavailable = true;
         } else {
            sourceFilters.put(var0, 0);
         }

         return 0;
      } else if (!ensureLowPassFilter()) {
         return 0;
      } else {
         updateLowPassAmount(var1);
         int var2 = lowPassFilter;
         Integer var3 = sourceFilters.get(var0);
         float var4 = Math.max(0.0F, Math.min(1.0F, var1));
         if (var3 != null && var3 == var2 && Math.abs(sourceAmounts.getOrDefault(var0, -1.0F) - var4) < 0.001F) {
            return var2;
         } else {
            AL10.alSourcei(var0, 131077, var2);
            if (AL10.alGetError() != 0) {
               unavailable = true;
               return 0;
            } else {
               sourceFilters.put(var0, var2);
               sourceAmounts.put(var0, var4);
               return var2;
            }
         }
      }
   }

   private static float lerp(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   private static void updateLowPassAmount(float var0) {
      float var1 = Math.max(0.0F, Math.min(1.0F, var0));
      if (!(Math.abs(lastLowPassAmount - var1) < 0.001F)) {
         EXTEfx.alFilterf(lowPassFilter, 1, lerp(1.0F, 0.88F, var1));
         EXTEfx.alFilterf(lowPassFilter, 2, lerp(1.0F, 0.08F, var1));
         lastLowPassAmount = var1;
      }
   }
}
