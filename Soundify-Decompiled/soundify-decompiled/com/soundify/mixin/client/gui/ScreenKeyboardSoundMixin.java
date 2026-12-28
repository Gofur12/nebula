package com.soundify.mixin.client.gui;

import com.soundify.feature.gui.GuiSoundPlayback;
import net.minecraft.class_11908;
import net.minecraft.class_310;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_437.class)
public class ScreenKeyboardSoundMixin {
   @Inject(method = "method_25404", at = @At("HEAD"))
   private void onKeyPressed(class_11908 var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1.method_74231() || class_310.method_1551().field_1690.field_1822.method_1417(var1)) {
         GuiSoundPlayback.isClosedByKey = true;
      }
   }
}
