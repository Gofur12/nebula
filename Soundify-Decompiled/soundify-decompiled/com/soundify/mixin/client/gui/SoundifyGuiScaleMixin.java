package com.soundify.mixin.client.gui;

import com.soundify.ui.UiScale;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(class_310.class)
public abstract class SoundifyGuiScaleMixin {
   @ModifyArg(method = "method_15993", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1041;method_15997(I)V"), index = 0)
   private int soundify$useScreenGuiScale(int var1) {
      return UiScale.resolve(var1);
   }
}
