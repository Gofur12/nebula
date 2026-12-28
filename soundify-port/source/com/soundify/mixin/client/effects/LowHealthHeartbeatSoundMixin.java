package com.soundify.mixin.client.effects;

import com.soundify.config.SoundifyConfig;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_746.class)
public class LowHealthHeartbeatSoundMixin {
   @Unique
   private static final float soundify$MIN_HEARTBEAT_VOLUME = 0.01F;
   @Unique
   private static final float soundify$HEARTBEAT_INTERVAL_MULTIPLIER = 1.15F;
   @Unique
   private static final int soundify$HEARTBEAT_FADE_IN_TICKS = 40;
   @Unique
   private static final float soundify$LOW_HEALTH_THRESHOLD = 4.0F;
   @Unique
   private float soundify$heartbeatFade;
   @Unique
   private static final int soundify$HEARTBEAT_FADE_OUT_TICKS = 60;
   @Unique
   private int soundify$nextHeartbeatTick;
   @Unique
   private float soundify$lastHeartbeatHealth = 4.0F;
   @Unique
   private boolean soundify$heartbeatActive;

   @Unique
   private float soundify$heartbeatVolume() {
      float var1 = this.soundify$heartbeatFade;
      return var1 * var1 * (3.0F - 2.0F * var1);
   }

   @Unique
   private float soundify$clamp01(float var1) {
      if (var1 < 0.0F) {
         return 0.0F;
      } else {
         return var1 > 1.0F ? 1.0F : var1;
      }
   }

   @Unique
   private void soundify$updateHeartbeatFade() {
      float var1 = this.soundify$heartbeatActive ? 0.025F : -0.016666668F;
      this.soundify$heartbeatFade = this.soundify$clamp01(this.soundify$heartbeatFade + var1);
   }

   @Inject(method = "method_3138", at = @At("TAIL"))
   private void soundify$updateHeartbeatState(float var1, CallbackInfo var2) {
      class_746 var3 = (class_746)this;
      if (this.soundify$isHeartbeatHealth(var3.method_6032())) {
         if (!this.soundify$heartbeatActive && this.soundify$heartbeatFade <= 0.0F) {
            this.soundify$nextHeartbeatTick = var3.field_6012;
         }

         this.soundify$heartbeatActive = true;
      } else {
         this.soundify$heartbeatActive = false;
      }
   }

   @Unique
   private int soundify$heartbeatIntervalTicks(float var1) {
      float var2 = (380.0F + var1 * 210.0F) * 1.15F;
      return Math.max(1, Math.round(var2 / 50.0F));
   }

   @Unique
   private boolean soundify$isHeartbeatHealth(float var1) {
      return var1 > 0.0F && var1 <= 4.0F;
   }

   @Inject(method = "method_5773", at = @At("HEAD"))
   private void soundify$tickHeartbeat(CallbackInfo var1) {
      class_746 var2 = (class_746)this;
      float var3 = var2.method_6032();
      boolean var4 = !var2.method_68878() && !var2.method_7325() && this.soundify$isHeartbeatHealth(var3);
      if (var4) {
         if (!this.soundify$heartbeatActive && this.soundify$heartbeatFade <= 0.0F) {
            this.soundify$nextHeartbeatTick = var2.field_6012;
         }

         this.soundify$lastHeartbeatHealth = var3;
      }

      this.soundify$heartbeatActive = var4;
      this.soundify$updateHeartbeatFade();
      if (!(this.soundify$heartbeatFade <= 0.0F)) {
         if (var2.field_6012 >= this.soundify$nextHeartbeatTick) {
            float var5 = this.soundify$heartbeatActive ? var3 : this.soundify$lastHeartbeatHealth;
            float var6 = 0.8F + (4.0F - var5) * 0.1F;
            float var7 = this.soundify$heartbeatVolume();
            if (var7 > 0.01F) {
               SoundPlayback.playOnPlayerConfigured(
                  var2, SoundTriggers.get("heartbeat"), var7, SoundifyConfig.get().mapCodePitchOverride("heartbeat", var6, 0.8F, 1.2F)
               );
            }

            this.soundify$nextHeartbeatTick = var2.field_6012 + this.soundify$heartbeatIntervalTicks(var5);
         }
      }
   }
}
