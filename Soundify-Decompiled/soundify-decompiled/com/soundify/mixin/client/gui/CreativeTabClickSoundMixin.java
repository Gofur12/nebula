package com.soundify.mixin.client.gui;

import com.soundify.feature.gui.CreativeTabSoundState;
import net.minecraft.class_1761;
import net.minecraft.class_481;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_481.class)
public class CreativeTabClickSoundMixin {
   @Shadow
   private static class_1761 field_2896;

   @Inject(method = "method_2466", at = @At("HEAD"))
   private void soundify$onSelectTab(class_1761 var1, CallbackInfo var2) {
      if (CreativeTabSoundState.isMouseDownInCreative() && field_2896 != var1) {
         CreativeTabSoundState.markPendingReleaseSound();
      }
   }
}
