package com.soundify.mixin.client.world;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_746.class)
public class ExperienceLevelUpSoundMixin {
   @Unique
   private static final int soundify$JOIN_LEVEL_GRACE_TICKS = 40;
   @Unique
   private int soundify$lastLevel = -1;

   @Inject(method = "method_3145", at = @At("TAIL"))
   private void soundify$onExperienceUpdated(float var1, int var2, int var3, CallbackInfo var4) {
      class_746 var5 = (class_746)this;
      if (var5.field_6012 < 40) {
         this.soundify$lastLevel = var3;
      } else if (this.soundify$lastLevel == -1) {
         this.soundify$lastLevel = var3;
      } else if (var3 <= this.soundify$lastLevel) {
         this.soundify$lastLevel = var3;
      } else {
         if (var3 % 5 != 0) {
            SoundPlayback.playOnPlayerConfigured(var5, "levelup", 0.3F);
         }

         this.soundify$lastLevel = var3;
      }
   }
}
