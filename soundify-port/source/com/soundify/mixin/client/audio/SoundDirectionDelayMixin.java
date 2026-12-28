package com.soundify.mixin.client.audio;

import com.soundify.sound.SoundPlaybackMetadata;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(class_638.class)
public abstract class SoundDirectionDelayMixin {
   @ModifyVariable(method = "method_43207(DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FFZJ)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private boolean soundify$useDistance(
      boolean var1, double var2, double var4, double var6, class_3414 var8, class_3419 var9, float var10, float var11, boolean var12, long var13
   ) {
      return var1 && !SoundPlaybackMetadata.isNonDirectional(var8.comp_3319());
   }
}
