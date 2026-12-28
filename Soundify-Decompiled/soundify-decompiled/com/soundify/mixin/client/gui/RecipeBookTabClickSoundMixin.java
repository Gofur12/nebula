package com.soundify.mixin.client.gui;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1144;
import net.minecraft.class_339;
import net.minecraft.class_512;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_339.class)
public abstract class RecipeBookTabClickSoundMixin {
   @Inject(method = "method_25354", at = @At("HEAD"), cancellable = true)
   private void soundify$playRecipeBookTabClick(class_1144 var1, CallbackInfo var2) {
      if (this instanceof class_512) {
         SoundPlayback.playUiConfigured("tab_click", SoundPlayback.applyConfiguredPitch("tab_click", 1.0F), 0.6F);
         var2.cancel();
      }
   }
}
