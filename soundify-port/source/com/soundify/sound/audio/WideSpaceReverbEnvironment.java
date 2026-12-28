package com.soundify.sound.audio;

import com.soundify.client.performance.SoundifyPerformanceMetrics;
import com.soundify.config.ReverbSettings;
import com.soundify.config.SoundifyConfig;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.class_1113;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3726;
import net.minecraft.class_3965;
import net.minecraft.class_638;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_3960;

public final class WideSpaceReverbEnvironment {
   private static long budgetTick = Long.MIN_VALUE;
   private static final double MAX_DISTANCE_SQUARED = 9216.0;
   private static long lastTraceTick = Long.MIN_VALUE;
   private static class_243 lastTracePos = null;
   private static class_638 cachedLevel;
   private static ReverbAcoustics.Environment environment = ReverbAcoustics.Environment.OPEN;
   private static final Map<Long, WideSpaceReverbEnvironment.SourceProbe> SOURCE_CACHE = new LinkedHashMap<>();
   private static int checksRemaining;
   private static int maxChecksPerTick = 1;

   private WideSpaceReverbEnvironment() {
   }

   public static void reset() {
      cachedLevel = null;
      lastTraceTick = Long.MIN_VALUE;
      lastTracePos = null;
      budgetTick = Long.MIN_VALUE;
      checksRemaining = 0;
      environment = ReverbAcoustics.Environment.OPEN;
      SOURCE_CACHE.clear();
   }

   public static float prepare() {
      return ReverbAcoustics.create(SoundifyConfig.get().reverb(), prepareEnvironment(), 0.0F).amount();
   }

   private static ReverbAcoustics.Environment trace(class_638 var0, class_243 var1, ReverbSettings var2) {
      int var3 = var2.quality().rays;
      int var4 = 0;
      int var5 = 0;
      float var6 = 0.0F;
      float var7 = 0.0F;
      float var8 = 0.0F;

      for (int var9 = 0; var9 < var3; var9++) {
         double var10 = 1.0 - 2.0 * (var9 + 0.5) / var3;
         double var12 = Math.sqrt(1.0 - var10 * var10);
         double var14 = var9 * 2.399963229728653;
         class_243 var16 = new class_243(Math.cos(var14) * var12, var10, Math.sin(var14) * var12);
         class_3965 var17 = rayCast(var0, var1, var1.method_1019(var16.method_1021(var2.quality().distance)));
         if (var17.method_17783() == class_240.field_1332) {
            var4++;
            if (var17.method_17780() != class_2350.field_11036) {
               var5++;
            }

            var6 += (float)var1.method_1022(var17.method_17784());
            class_2680 var18 = var0.method_8320(var17.method_17777());
            ReverbSettings.Material var19 = var2.material(ReverbMaterialClassifier.classify(var18));
            var7 += var19.reflection * (var18.method_26234(var0, var17.method_17777()) ? 1.0F : 0.7F);
            var8 += var19.absorption;
         }
      }

      return ReverbAcoustics.Environment.measured(var3, var4, var5, var6, var7, var8);
   }

   private static long coarseKey(class_243 var0) {
      int var1 = (int)Math.floor(var0.field_1352 / 2.0);
      int var2 = (int)Math.floor(var0.field_1351 / 2.0);
      int var3 = (int)Math.floor(var0.field_1350 / 2.0);
      return (var1 & 2097151L) << 42 | (var2 & 1048575L) << 22 | var3 & 4194303L;
   }

   public static float amount(class_1113 var0, float var1) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 != null && var2.field_1724 != null && var0 != null && !var0.method_4787()) {
         class_243 var3 = new class_243(var0.method_4784(), var0.method_4779(), var0.method_4778());
         class_243 var4 = var2.field_1773.method_19418().method_71156();
         double var5 = var4.method_1025(var3);
         if (var5 > 9216.0) {
            return 0.0F;
         }

         if (!(var5 < 4.0) && !(var5 > 1024.0) && !(var1 <= 0.0F)) {
            long var7 = coarseKey(var3);
            long var9 = var2.field_1687.method_75260();
            WideSpaceReverbEnvironment.SourceProbe var11 = SOURCE_CACHE.get(var7);
            if (var11 != null && var9 >= var11.tick && var9 - var11.tick < 30L && var11.listener.method_1025(var4) < 9.0) {
               return var1 * var11.gain;
            }

            if (checksRemaining <= 0) {
               return var1 * (var11 == null ? 1.0F : var11.gain);
            }

            checksRemaining--;
            class_3965 var12 = rayCast(var2.field_1687, var4, var3);
            float var13 = 1.0F;
            if (var12.method_17783() == class_240.field_1332 && var12.method_17784().method_1025(var3) > 2.0) {
               class_2680 var14 = var2.field_1687.method_8320(var12.method_17777());
               ReverbSettings.Material var15 = SoundifyConfig.get().reverb().material(ReverbMaterialClassifier.classify(var14));
               var13 = 1.0F - SoundifyConfig.get().reverb().materialInfluence() * (0.15F + var15.absorption * 0.4F);
            }

            if (SOURCE_CACHE.size() >= 256) {
               SOURCE_CACHE.remove(SOURCE_CACHE.keySet().iterator().next());
            }

            SOURCE_CACHE.put(var7, new WideSpaceReverbEnvironment.SourceProbe(var9, var4, var13));
            return var1 * var13;
         } else {
            return var1;
         }
      } else {
         return 0.0F;
      }
   }

   private static class_3965 rayCast(class_638 var0, class_243 var1, class_243 var2) {
      return (class_3965)class_1922.method_17744(var1, var2, var0, (var3, var4) -> {
         if (!var0.method_22340(var4)) {
            return class_3965.method_17778(var2, class_2350.field_11036, var4.method_10062());
         }

         class_2680 var5 = var0.method_8320(var4);
         class_265 var6 = class_3960.field_17558.get(var5, var0, var4, class_3726.method_16194());
         return var0.method_17745(var1, var2, var4, var6, var5);
      }, var1x -> class_3965.method_17778(var2, class_2350.field_11036, class_2338.method_49638(var2)));
   }

   public static float amount(class_1113 var0) {
      return amount(var0, prepare());
   }

   public static ReverbAcoustics.Environment prepareEnvironment() {
      class_310 var0 = class_310.method_1551();
      if (var0.field_1724 != null && var0.field_1687 != null) {
         class_638 var1 = var0.field_1687;
         if (var1 != cachedLevel) {
            reset();
            cachedLevel = var1;
         }

         long var2 = var1.method_75260();
         ReverbSettings var4 = SoundifyConfig.get().reverb();
         if (var2 != budgetTick) {
            budgetTick = var2;
            checksRemaining = Math.min(var4.quality().sourceChecks, maxChecksPerTick);
         }

         class_243 var5 = var0.field_1773.method_19418().method_71156();
         long var6 = Math.max(var4.quality().intervalTicks, 20L);
         if (lastTraceTick != Long.MIN_VALUE
            && var2 >= lastTraceTick
            && var2 - lastTraceTick < var6
            && lastTracePos != null
            && var5.method_1025(lastTracePos) < 6.25) {
            return environment;
         }

         lastTraceTick = var2;
         lastTracePos = var5;
         long var8 = SoundifyPerformanceMetrics.startTimer();

         try {
            environment = trace(var1, var5, var4);
         } finally {
            SoundifyPerformanceMetrics.recordReverbTrace(var8);
         }

         return environment;
      } else {
         reset();
         return environment;
      }
   }

   private record SourceProbe(long tick, class_243 listener, float gain) {
   }
}
