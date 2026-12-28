package com.soundify.mixin.client.item;

import com.soundify.feature.item.FishingCatchSoundTracker;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1787;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1787.class)
public class FishingRodReelSoundMixin {
   @Inject(method = "method_7836", at = @At("HEAD"))
   private void soundify$recordReel(class_1937 var1, class_1657 var2, class_1268 var3, CallbackInfoReturnable<class_1269> var4) {
      if (var1.method_8608() && var2 == class_310.method_1551().field_1724) {
         FishingCatchSoundTracker.onReel(var2);
      }
   }
}
