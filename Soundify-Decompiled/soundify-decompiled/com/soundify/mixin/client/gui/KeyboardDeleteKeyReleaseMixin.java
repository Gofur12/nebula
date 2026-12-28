package com.soundify.mixin.client.gui;

import com.soundify.feature.gui.typing.KeyboardSoundHandler;
import net.minecraft.class_11908;
import net.minecraft.class_309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_309.class)
public class KeyboardDeleteKeyReleaseMixin {
   @Inject(method = "method_1466", at = @At("HEAD"))
   private void soundify$resetDeleteKeyHold(long var1, int var3, class_11908 var4, CallbackInfo var5) {
      if (var4.comp_4795() == 42 || var4.comp_4795() == 76) {
         if (var3 == 1) {
            KeyboardSoundHandler.pressDeleteKey(var4.method_75377());
         } else if (var3 == -1) {
            KeyboardSoundHandler.repeatDeleteKey(var4.method_75377());
         } else if (var3 == 0) {
            KeyboardSoundHandler.releaseDeleteKey();
         }
      }
   }
}
