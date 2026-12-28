package com.soundify.mixin.client.network;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1685;
import net.minecraft.class_2775;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class TridentReturnSoundMixin {
   @Shadow
   private class_638 field_3699;

   @Inject(
      method = "method_11150",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
         shift = Shift.AFTER
      )
   )
   private void soundify$onTridentCaught(class_2775 var1, CallbackInfo var2) {
      class_746 var3 = class_310.method_1551().field_1724;
      if (this.field_3699 != null && var3 != null && var1.method_11912() == var3.method_5628()) {
         if (this.field_3699.method_8469(var1.method_11915()) instanceof class_1685 var4
            && !var4.method_31481()
            && var4.method_24921() == var3
            && var4.method_7441()) {
            SoundPlayback.playOnPlayerConfigured(var3, "trident_return", 1.0F);
         }
      }
   }
}
