package com.soundify.mixin.client.audio;

import com.soundify.sound.audio.ReverbAcoustics;
import com.soundify.sound.audio.SoundifyAudioChannel;
import com.soundify.sound.audio.SoundifyAudioEffects;
import net.minecraft.class_4224;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4224.class)
public abstract class SoundifyAudioChannelMixin implements SoundifyAudioChannel {
   @Unique
   private float soundify$basePitch = 1.0F;
   @Unique
   private float soundify$underwaterAmount;
   @Unique
   private float soundify$underwaterPitchMultiplier = 1.0F;
   @Unique
   private static final float SOUNDIFY_AUDIO_EPSILON = 0.001F;
   @Shadow
   @Final
   private int field_18893;
   @Unique
   private float soundify$reverbAmount;
   @Unique
   private float soundify$underwaterBassReverbAmount;
   @Unique
   private ReverbAcoustics.Frame soundify$reverb = ReverbAcoustics.Frame.DEFAULT;

   @Inject(method = "method_19651", at = @At("TAIL"))
   private void soundify$enableStereoSpatialization(float var1, CallbackInfo var2) {
      this.soundify$setSpatialization(1);
   }

   @Inject(method = "method_19646", at = @At("HEAD"))
   private void soundify$clearAudioEnvironmentOnDestroy(CallbackInfo var1) {
      this.soundify$clearAudioEnvironment();
   }

   @Unique
   private void soundify$clearAudioEnvironment() {
      this.soundify$underwaterAmount = 0.0F;
      this.soundify$reverb = ReverbAcoustics.Frame.DEFAULT;
      this.soundify$reverbAmount = 0.0F;
      this.soundify$underwaterBassReverbAmount = 0.0F;
      this.soundify$underwaterPitchMultiplier = 1.0F;
      SoundifyAudioEffects.clearSource(this.field_18893);
      this.soundify$applyPitch();
   }

   @Unique
   private void soundify$applyPitch() {
      AL10.alSourcef(this.field_18893, 4099, Math.max(0.05F, this.soundify$basePitch * this.soundify$underwaterPitchMultiplier));
   }

   @Inject(method = "method_19650", at = @At("HEAD"))
   private void soundify$applyAudioEnvironmentOnPlay(CallbackInfo var1) {
      SoundifyAudioEffects.applyToSource(
         this.field_18893, this.soundify$underwaterAmount, this.soundify$reverbAmount, this.soundify$underwaterBassReverbAmount, this.soundify$reverb
      );
      this.soundify$applyPitch();
   }

   @Inject(method = "method_19639", at = @At("TAIL"))
   private void soundify$applyUnderwaterPitch(float var1, CallbackInfo var2) {
      this.soundify$basePitch = var1;
      this.soundify$applyPitch();
   }

   @Inject(method = "method_19655", at = @At("HEAD"))
   private void soundify$clearAudioEnvironmentOnStop(CallbackInfo var1) {
      this.soundify$clearAudioEnvironment();
   }

   @Inject(method = "method_19657", at = @At("TAIL"))
   private void soundify$restoreAutomaticSpatialization(CallbackInfo var1) {
      this.soundify$setSpatialization(2);
   }

   @Override
   public void soundify$setAudioEnvironment(float var1, float var2, float var3, float var4, ReverbAcoustics.Frame var5) {
      if (!(Math.abs(this.soundify$underwaterAmount - var1) < 0.001F)
         || !(Math.abs(this.soundify$reverbAmount - var2) < 0.001F)
         || !(Math.abs(this.soundify$underwaterBassReverbAmount - var3) < 0.001F)
         || !(Math.abs(this.soundify$underwaterPitchMultiplier - var4) < 0.001F)
         || !this.soundify$reverb.equals(var5)) {
         this.soundify$underwaterAmount = var1;
         this.soundify$reverb = var5;
         this.soundify$reverbAmount = var2;
         this.soundify$underwaterBassReverbAmount = var3;
         this.soundify$underwaterPitchMultiplier = var4;
         SoundifyAudioEffects.applyToSource(this.field_18893, var1, var2, var3, var5);
         this.soundify$applyPitch();
      }
   }

   @Unique
   private void soundify$setSpatialization(int var1) {
      if (AL.getCapabilities() != null && AL.getCapabilities().AL_SOFT_source_spatialize) {
         AL10.alSourcei(this.field_18893, 4628, var1);
      }
   }
}
