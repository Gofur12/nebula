package com.soundify.mixin.client.combat;

import com.soundify.config.SoundifyConfig;
import com.soundify.feature.combat.CombatSoundHandler;
import com.soundify.feature.item.arrow.ArrowPlayerHitSoundTracker;
import com.soundify.feature.item.arrow.LocalArrowSoundPacketTracker;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1667;
import net.minecraft.class_1679;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3966;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1665.class)
public abstract class LocalArrowEntityHitSoundMixin {
   @Unique
   private boolean soundify$hitPlayer;

   @Unique
   private boolean soundify$isArrowHitSound(class_3414 var1) {
      return var1 == class_3417.field_15151 || var1 == class_3417.field_14636;
   }

   @Redirect(method = "method_7454", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1665;method_5783(Lnet/minecraft/class_3414;FF)V"))
   private void soundify$replaceLocalArrowEntityHitSound(class_1665 var1, class_3414 var2, float var3, float var4) {
      boolean var5 = this.soundify$hitPlayer;
      this.soundify$hitPlayer = false;
      if (!this.soundify$isArrowHitSound(var2) || !this.soundify$isLocalPlayerBowOrCrossbowArrow(var1)) {
         var1.method_5783(var2, var3, var4);
      } else if (!var1.method_73183().method_8608()) {
         var1.method_5783(var2, var3, var4);
      } else {
         if (var1.method_73183().method_8608()) {
            LocalArrowSoundPacketTracker.record(var2, var1.method_23317(), var1.method_23318(), var1.method_23321());
         }

         if (!var5) {
            this.soundify$playLocalArrowImpactSound(var1, var3);
         }
      }
   }

   @Inject(method = "method_7454", at = @At("HEAD"))
   private void soundify$trackLocalArrowEntityHit(class_3966 var1, CallbackInfo var2) {
      class_1665 var3 = (class_1665)this;
      this.soundify$hitPlayer = var1.method_17782() instanceof class_1657;
      if (var3.method_73183().method_8608()) {
         CombatSoundHandler.getInstance().onLocalArrowEntityHit(var3, var1.method_17782());
         if (this.soundify$hitPlayer && var3.method_73183() instanceof class_638 var4 && this.soundify$isLocalPlayerBowOrCrossbowArrow(var3)) {
            ArrowPlayerHitSoundTracker.getInstance().recordLocalPlayerHit(var4, var3.method_5628(), var1.method_17782().method_5628());
         }
      }
   }

   @Unique
   private void soundify$playLocalArrowImpactSound(class_1665 var1, float var2) {
      String var3 = var1.method_5809() ? "flame_hit" : "arrow_hit";
      float var4 = SoundifyConfig.get().sampleCodePitch(var3, var1.method_73183().method_8409());
      SoundPlayback.playOnEntityConfigured(var1, SoundTriggers.get(var3), class_3419.field_15248, var2, var4);
   }

   @Unique
   private boolean soundify$isLocalPlayerBowOrCrossbowArrow(class_1665 var1) {
      if (!(var1 instanceof class_1667) && !(var1 instanceof class_1679)) {
         return false;
      } else {
         class_310 var2 = class_310.method_1551();
         if (var2.field_1724 == null) {
            return false;
         } else {
            class_1297 var3 = var1.method_24921();
            if (var3 != null && var3.method_5667().equals(var2.field_1724.method_5667())) {
               class_1799 var4 = var1.method_59958();
               return var4 == null || var4.method_7960() || var4.method_31574(class_1802.field_8102) || var4.method_31574(class_1802.field_8399);
            } else {
               return false;
            }
         }
      }
   }
}
