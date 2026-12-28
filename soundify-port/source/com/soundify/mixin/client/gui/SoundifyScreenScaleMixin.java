package com.soundify.mixin.client.gui;

import com.soundify.ui.UiScale;
import net.minecraft.class_310;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_310.class)
public abstract class SoundifyScreenScaleMixin {
   @Inject(method = "method_1507", at = @At("TAIL"))
   private void soundify$refreshScreenScale(class_437 var1, CallbackInfo var2) {
      UiScale.refresh();
   }
}
