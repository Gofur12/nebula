package com.soundify.mixin.client.audio;

import com.soundify.client.performance.SoundifyPerformanceMetrics;
import com.soundify.sound.audio.ReverbAcoustics;
import com.soundify.sound.audio.SoundifyAudioChannel;
import com.soundify.sound.audio.SoundifyAudioEffects;
import java.util.ConcurrentModificationException;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_1113;
import net.minecraft.class_1140;
import net.minecraft.class_310;
import net.minecraft.class_4235;
import net.minecraft.class_638;
import net.minecraft.class_1140.class_11518;
import net.minecraft.class_4235.class_4236;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1140.class)
public abstract class SoundifyAudioEngineMixin {
   @Unique
   private class_638 soundify$lastLevel;
   @Unique
   private boolean soundify$effectsApplied;
   @Shadow
   @Final
   private Map<class_1113, class_4236> field_18950;
   @Final
   @Shadow
   private class_4235 field_18949;
   @Unique
   private final Map<class_1113, SoundifyAudioEngineMixin.AppliedEnvironment> soundify$lastEnvironments = new IdentityHashMap<>();
   @Unique
   private long soundify$metricsTickStarted;

   @Inject(method = "method_20185", at = @At("RETURN"))
   private void soundify$finishMetricsTick(boolean var1, CallbackInfo var2) {
      SoundifyPerformanceMetrics.recordSoundEngineTick(this.soundify$metricsTickStarted);
      this.soundify$metricsTickStarted = 0L;
   }

   @Unique
   private void soundify$applyEnvironment(class_1113 var1, class_4236 var2, SoundifyAudioEffects.EnvironmentSnapshot var3) {
      float var4 = SoundifyAudioEffects.underwaterAmount(var1, var3);
      float var5 = SoundifyAudioEffects.wideReverbAmount(var1, var3);
      float var6 = SoundifyAudioEffects.underwaterBassReverbAmount(var1, var3);
      float var7 = SoundifyAudioEffects.underwaterPitchMultiplier(var1, var3);
      SoundifyAudioEngineMixin.AppliedEnvironment var8 = this.soundify$lastEnvironments.get(var1);
      if (var8 == null || var8.channel() != var2 || !var8.reverb().equals(var3.reverb()) || !var8.matches(var4, var5, var6, var7)) {
         this.soundify$lastEnvironments.put(var1, new SoundifyAudioEngineMixin.AppliedEnvironment(var2, var4, var5, var6, var7, var3.reverb()));
         var2.method_19735(var5x -> ((SoundifyAudioChannel)var5x).soundify$setAudioEnvironment(var4, var5, var6, var7, var3.reverb()));
      }
   }

   @Inject(method = "method_4854(Lnet/minecraft/class_1113;)Lnet/minecraft/class_1140$class_11518;", at = @At("RETURN"))
   private void soundify$recordSoundInstance(class_1113 var1, CallbackInfoReturnable<class_11518> var2) {
      if (var2.getReturnValue() != class_11518.field_60956) {
         SoundifyPerformanceMetrics.recordSoundInstance();
         class_4236 var3 = this.field_18950.get(var1);
         if (var3 != null && SoundifyAudioEffects.effectsConfigured()) {
            SoundifyAudioEffects.EnvironmentSnapshot var4 = SoundifyAudioEffects.capture();
            this.soundify$effectsApplied = var4.effectsEnabled();
            this.soundify$applyEnvironment(var1, var3, var4);
         }
      }
   }

   @Inject(method = "method_20185", at = @At("HEAD"))
   private void soundify$startMetricsTick(boolean var1, CallbackInfo var2) {
      this.soundify$metricsTickStarted = SoundifyPerformanceMetrics.startTimer();
   }

   @Inject(method = {"method_4837", "method_4856"}, at = @At("HEAD"))
   private void soundify$resetAudioEffects(CallbackInfo var1) {
      SoundifyAudioEffects.resetEnvironment();
      this.soundify$effectsApplied = false;
      this.soundify$lastEnvironments.clear();
      this.field_18949.method_19727(var0 -> {
         var0.forEach(var0x -> ((SoundifyAudioChannel)var0x).soundify$setAudioEnvironment(0.0F, 0.0F, 0.0F, 1.0F, ReverbAcoustics.Frame.DEFAULT));
         SoundifyAudioEffects.reset();
      });
   }

   @Inject(method = "method_20185", at = @At("TAIL"))
   private void soundify$updateAudioEnvironment(boolean var1, CallbackInfo var2) {
      class_638 var3 = class_310.method_1551().field_1687;
      if (var3 != this.soundify$lastLevel) {
         this.soundify$lastLevel = var3;
         this.soundify$effectsApplied = false;
         this.soundify$lastEnvironments.clear();
         SoundifyAudioEffects.resetEnvironment();
         this.field_18949.method_19727(var0 -> {
            var0.forEach(var0x -> ((SoundifyAudioChannel)var0x).soundify$setAudioEnvironment(0.0F, 0.0F, 0.0F, 1.0F, ReverbAcoustics.Frame.DEFAULT));
            SoundifyAudioEffects.reset();
         });
      }

      if (!var1) {
         boolean var4 = SoundifyAudioEffects.effectsConfigured();
         if (this.field_18950.isEmpty()) {
            if (!var4) {
               this.soundify$effectsApplied = false;
               this.soundify$lastEnvironments.clear();
            }
         } else if (var4 || this.soundify$effectsApplied) {
            SoundifyAudioEffects.EnvironmentSnapshot var5 = SoundifyAudioEffects.capture();
            this.soundify$effectsApplied = var5.effectsEnabled();

            try {
               for (Entry var7 : this.field_18950.entrySet()) {
                  if (this.field_18950.get(var7.getKey()) == var7.getValue()) {
                     this.soundify$applyEnvironment((class_1113)var7.getKey(), (class_4236)var7.getValue(), var5);
                  }
               }
            } catch (ConcurrentModificationException var9) {
               this.soundify$lastEnvironments.clear();
               return;
            }

            if (!var5.effectsEnabled()) {
               this.soundify$lastEnvironments.clear();
            } else {
               try {
                  this.soundify$lastEnvironments.keySet().retainAll(this.field_18950.keySet());
               } catch (ConcurrentModificationException var8) {
                  this.soundify$lastEnvironments.clear();
               }
            }
         }
      }
   }

   @Unique
   private record AppliedEnvironment(
      class_4236 channel,
      float underwaterAmount,
      float reverbAmount,
      float underwaterBassReverbAmount,
      float underwaterPitchMultiplier,
      ReverbAcoustics.Frame reverb
   ) {
      private boolean matches(float var1, float var2, float var3, float var4) {
         return Math.abs(this.underwaterAmount - var1) < 0.001F
            && Math.abs(this.reverbAmount - var2) < 0.001F
            && Math.abs(this.underwaterBassReverbAmount - var3) < 0.001F
            && Math.abs(this.underwaterPitchMultiplier - var4) < 0.001F;
      }
   }
}
