package com.soundify.mixin.client.combat;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_638.class)
public class MaceSmashSoundMixin {
   @Unique
   private static final SoundPitch soundify$macePitch = new SoundPitch("mace_attack");

   @Inject(method = "method_43207(DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FFZJ)V", at = @At("HEAD"))
   private void onMaceSmashSound(
      double var1, double var3, double var5, class_3414 var7, class_3419 var8, float var9, float var10, boolean var11, long var12, CallbackInfo var14
   ) {
      if (var7.comp_3319().equals(class_3417.field_49785.comp_3319()) || var7.comp_3319().equals(class_3417.field_49924.comp_3319())) {
         class_638 var15 = (class_638)this;
         float var16 = soundify$macePitch.next(var15.method_8409());
         SoundPlayback.playLocalConfigured(var15, var1, var3, var5, SoundTriggers.get("mace_attack"), var8, 0.65F, var16, var11);
      }
   }
}
