package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1774;
import net.minecraft.class_1838;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1774.class)
public class EndCrystalPlaceSoundMixin {
   @Inject(method = "method_7884", at = @At("RETURN"))
   private void soundify$playEndCrystalPlaceSound(class_1838 var1, CallbackInfoReturnable<class_1269> var2) {
      class_1657 var3 = var1.method_8036();
      if (var2.getReturnValue() == class_1269.field_5812 && var3 != null && var1.method_8045().method_8608() && var3 == class_310.method_1551().field_1724) {
         SoundPlayback.playOnPlayerConfigured(var3, "end_crystal_place", 0.8F);
      }
   }
}
