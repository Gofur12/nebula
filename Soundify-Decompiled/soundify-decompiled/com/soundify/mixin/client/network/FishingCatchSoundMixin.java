package com.soundify.mixin.client.network;

import com.soundify.feature.item.FishingCatchSoundTracker;
import net.minecraft.class_2604;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class FishingCatchSoundMixin {
   @Inject(method = "method_11112", at = @At("TAIL"))
   private void soundify$onFishingLoot(class_2604 var1, CallbackInfo var2) {
      FishingCatchSoundTracker.onLootSpawn(var1);
   }
}
