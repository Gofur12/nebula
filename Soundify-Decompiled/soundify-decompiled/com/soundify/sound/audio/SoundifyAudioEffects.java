package com.soundify.sound.audio;

import com.soundify.config.SoundifyConfig;
import com.soundify.security.LoginStateManager;
import com.soundify.sound.SoundPlaybackMetadata;
import com.soundify.sound.catalog.CustomSounds;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1113;
import net.minecraft.class_3419;
import net.minecraft.class_1113.class_1114;

public final class SoundifyAudioEffects {
   private static long lastReverbUpdate;
   private static ReverbAcoustics.Frame reverbFrame = ReverbAcoustics.Frame.DEFAULT;
   private static final Map<SoundifyAudioEffects.SoundClassificationKey, Boolean> ENVIRONMENT_CLASSIFICATION_CACHE = new ConcurrentHashMap<>();
   private static final int MAX_ENVIRONMENT_CLASSIFICATIONS = 512;
   private static final SoundifyAudioEffects.EnvironmentSnapshot DISABLED_SNAPSHOT = new SoundifyAudioEffects.EnvironmentSnapshot(
      false, false, false, false, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F
   );

   public static boolean effectsEnabled() {
      return capture().effectsEnabled();
   }

   public static boolean isListenerUnderwater() {
      return capture().listenerUnderwater();
   }

   public static void applyToSource(int var0, float var1, float var2, float var3, ReverbAcoustics.Frame var4) {
      UnderwaterAudioEffect.applyToSource(var0, var1);
      WideSpaceReverbEffect.applyToSource(var0, var2, var1, var3, var4);
   }

   private static boolean isUiOrMusicSound(class_1113 var0) {
      String var1 = soundLocation(var0);
      return hasSoundToken(var1, "gui")
         || hasSoundToken(var1, "ui")
         || hasSoundToken(var1, "hud")
         || hasSoundToken(var1, "inventory")
         || hasSoundToken(var1, "menu")
         || hasSoundToken(var1, "button")
         || hasSoundToken(var1, "screen")
         || hasSoundToken(var1, "music")
         || hasSoundToken(var1, "record")
         || hasSoundToken(var1, "records");
   }

   public static float underwaterBassReverbAmount(class_1113 var0, SoundifyAudioEffects.EnvironmentSnapshot var1) {
      return var1.underwaterEnabled() && shouldApplyUnderwaterEffects(var0)
         ? var1.listenerUnderwaterAmount() * var1.underwaterBassReverbStrengthMultiplier()
         : 0.0F;
   }

   public static void reset() {
      UnderwaterAudioEffect.reset();
      WideSpaceReverbEffect.reset();
   }

   private static boolean isSoundTokenSeparator(char var0) {
      return var0 == ':' || var0 == '/' || var0 == '.' || var0 == '_' || var0 == '-';
   }

   public static SoundifyAudioEffects.EnvironmentSnapshot capture() {
      SoundifyConfig var0 = SoundifyConfig.get();
      boolean var1 = effectsAllowed();
      boolean var2 = var1 && var0.underwaterAudioEnabled();
      boolean var3 = var1 && var0.wideReverbEnabled();
      if (!var2 && !var3) {
         UnderwaterFadeState.update(false);
         lastReverbUpdate = 0L;
         reverbFrame = ReverbAcoustics.Frame.DEFAULT;
         return DISABLED_SNAPSHOT;
      } else {
         boolean var4 = var2 && UnderwaterAudioEffect.isListenerUnderwater();
         float var5 = UnderwaterFadeState.update(var4, var0.reverb().transitionSeconds());
         float var6 = var4 ? Math.max(0.05F, 1.0F - var0.underwaterPitchReduction()) : 1.0F;
         ReverbAcoustics.Environment var7 = WideSpaceReverbEnvironment.prepareEnvironment();
         long var8 = System.nanoTime();
         ReverbAcoustics.Frame var10 = ReverbAcoustics.create(var0.reverb(), var7, var5);
         float var11 = lastReverbUpdate == 0L
            ? 1.0F
            : ReverbAcoustics.smoothing(Math.min(0.1F, (float)(var8 - lastReverbUpdate) / 1.0E9F), var0.reverb().transitionSeconds());
         ReverbAcoustics.Frame var12 = reverbFrame.blend(var10, var11);
         reverbFrame = new ReverbAcoustics.Frame(var12.air(), var12.water(), var12.amount(), var5);
         lastReverbUpdate = var8;
         float var13 = var3 ? reverbFrame.amount() : 0.0F;
         return new SoundifyAudioEffects.EnvironmentSnapshot(
            var2 || var3,
            var2,
            var3,
            var4,
            var5,
            var6,
            var0.underwaterLowpassStrengthMultiplier(),
            var0.underwaterBassReverbStrengthMultiplier(),
            var0.wideReverbStrengthMultiplier(),
            var13,
            reverbFrame
         );
      }
   }

   public static float updateUnderwaterAmount(boolean var0) {
      return UnderwaterFadeState.update(var0);
   }

   private SoundifyAudioEffects() {
   }

   public static float underwaterAmount(class_1113 var0, SoundifyAudioEffects.EnvironmentSnapshot var1) {
      return var1.underwaterEnabled() && shouldApplyUnderwaterEffects(var0)
         ? var1.listenerUnderwaterAmount() * var1.underwaterLowpassStrengthMultiplier()
         : 0.0F;
   }

   public static boolean effectsConfigured() {
      if (!effectsAllowed()) {
         return false;
      }

      SoundifyConfig var0 = SoundifyConfig.get();
      return var0.underwaterAudioEnabled() || var0.wideReverbEnabled();
   }

   public static void resetEnvironment() {
      UnderwaterFadeState.reset();
      WideSpaceReverbEnvironment.reset();
      reverbFrame = ReverbAcoustics.Frame.DEFAULT;
      lastReverbUpdate = 0L;
      ENVIRONMENT_CLASSIFICATION_CACHE.clear();
   }

   private static String soundLocation(class_1113 var0) {
      try {
         return var0.method_4776().method_4767().toString().toLowerCase(Locale.ROOT);
      } catch (RuntimeException var2) {
         return "";
      }
   }

   private static boolean effectsAllowed() {
      return LoginStateManager.hasAuthenticatedSession();
   }

   public static float underwaterAmount(class_1113 var0, float var1) {
      if (effectsAllowed() && SoundifyConfig.get().underwaterAudioEnabled()) {
         return shouldApplyUnderwaterEffects(var0) ? var1 : 0.0F;
      } else {
         return 0.0F;
      }
   }

   private static boolean hasSoundToken(String var0, String var1) {
      for (int var2 = var0.indexOf(var1); var2 >= 0; var2 = var0.indexOf(var1, var2 + 1)) {
         int var3 = var2 - 1;
         int var4 = var2 + var1.length();
         if ((var3 < 0 || isSoundTokenSeparator(var0.charAt(var3))) && (var4 >= var0.length() || isSoundTokenSeparator(var0.charAt(var4)))) {
            return true;
         }
      }

      return false;
   }

   public static float wideReverbAmount(class_1113 var0, SoundifyAudioEffects.EnvironmentSnapshot var1) {
      return var1.reverbEnabled() && shouldApplyEnvironmentalEffects(var0)
         ? WideSpaceReverbEnvironment.amount(var0, var1.listenerReverbAmount()) * var1.wideReverbStrengthMultiplier()
         : 0.0F;
   }

   private static boolean shouldApplyEnvironmentalEffects(class_1113 var0) {
      if (var0 != null && !SoundPlaybackMetadata.isNonDirectional(var0.method_4775()) && !var0.method_4787() && var0.method_4777() != class_1114.field_5478) {
         class_3419 var1 = var0.method_4774();
         SoundifyAudioEffects.SoundClassificationKey var2 = new SoundifyAudioEffects.SoundClassificationKey(
            soundLocation(var0), var1, var0.method_4787(), var0.method_4777()
         );
         if (!ENVIRONMENT_CLASSIFICATION_CACHE.containsKey(var2) && ENVIRONMENT_CLASSIFICATION_CACHE.size() >= 512) {
            ENVIRONMENT_CLASSIFICATION_CACHE.clear();
         }

         return ENVIRONMENT_CLASSIFICATION_CACHE.computeIfAbsent(
            var2, var2x -> !isUiOrMusicSound(var0) && var1 != class_3419.field_15250 && var1 != class_3419.field_15253 && var1 != class_3419.field_15247
         );
      } else {
         return false;
      }
   }

   public static float wideReverbAmount(class_1113 var0) {
      if (!effectsAllowed()) {
         return 0.0F;
      }

      SoundifyConfig var1 = SoundifyConfig.get();
      return var1.wideReverbEnabled() && shouldApplyEnvironmentalEffects(var0)
         ? WideSpaceReverbEnvironment.amount(var0) * var1.wideReverbStrengthMultiplier()
         : 0.0F;
   }

   private static boolean shouldApplyUnderwaterEffects(class_1113 var0) {
      if (var0 == null) {
         return false;
      }

      CustomSounds.SoundEntry var1 = SoundPlaybackMetadata.entry(var0.method_4775());
      return var1 == null ? shouldApplyEnvironmentalEffects(var0) : var1.underwater();
   }

   public static float underwaterPitchMultiplier(class_1113 var0, SoundifyAudioEffects.EnvironmentSnapshot var1) {
      return var1.underwaterEnabled() && var1.listenerUnderwater() && shouldApplyUnderwaterEffects(var0) ? var1.underwaterPitchMultiplier() : 1.0F;
   }

   public static void clearSource(int var0) {
      UnderwaterAudioEffect.clearSource(var0);
      WideSpaceReverbEffect.clearSource(var0);
   }

   public static float underwaterPitchMultiplier(class_1113 var0, boolean var1) {
      return effectsAllowed() && SoundifyConfig.get().underwaterAudioEnabled() && var1 && shouldApplyUnderwaterEffects(var0)
         ? Math.max(0.05F, 1.0F - SoundifyConfig.get().underwaterPitchReduction())
         : 1.0F;
   }

   public record EnvironmentSnapshot(
      boolean effectsEnabled,
      boolean underwaterEnabled,
      boolean reverbEnabled,
      boolean listenerUnderwater,
      float listenerUnderwaterAmount,
      float underwaterPitchMultiplier,
      float underwaterLowpassStrengthMultiplier,
      float underwaterBassReverbStrengthMultiplier,
      float wideReverbStrengthMultiplier,
      float listenerReverbAmount,
      ReverbAcoustics.Frame reverb
   ) {
      public EnvironmentSnapshot(
         boolean var1, boolean var2, boolean var3, boolean var4, float var5, float var6, float var7, float var8, float var9, float var10
      ) {
         this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, ReverbAcoustics.Frame.DEFAULT);
      }
   }

   private record SoundClassificationKey(String location, class_3419 source, boolean relative, class_1114 attenuation) {
   }
}
