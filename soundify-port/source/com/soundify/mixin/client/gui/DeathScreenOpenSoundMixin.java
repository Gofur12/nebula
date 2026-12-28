package com.soundify.mixin.client.gui;

import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_310;
import net.minecraft.class_418;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_310.class)
public abstract class DeathScreenOpenSoundMixin {
   @Shadow
   private class_437 field_1755;

   @Inject(method = "method_1507", at = @At("HEAD"))
   private void soundify$playDeathSoundOnDeathScreen(class_437 var1, CallbackInfo var2) {
      if (var1 instanceof class_418 && !(this.field_1755 instanceof class_418)) {
         this.soundify$playDeathSound();
      }
   }

   @Unique
   private void soundify$playDeathSound() {
      SoundPlayback.playUi(SoundTriggers.get("player_died"), 1.0F, 1.0F);
   }
}
