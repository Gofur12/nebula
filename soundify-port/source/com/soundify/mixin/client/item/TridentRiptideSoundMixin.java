package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1835;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1835.class)
public class TridentRiptideSoundMixin {
   @Inject(
      method = "method_7840",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1657;method_40126(IFLnet/minecraft/class_1799;)V", shift = Shift.AFTER)
   )
   private void soundify$playRiptideUseSound(class_1799 var1, class_1937 var2, class_1309 var3, int var4, CallbackInfoReturnable<Boolean> var5) {
      if (var2.method_8608() && var3 instanceof class_1657 var6 && var6 == class_310.method_1551().field_1724) {
         SoundPlayback.playOnPlayerConfigured(var6, "riptide_use", 1.0F);
      }
   }
}
