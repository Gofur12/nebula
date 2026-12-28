package com.soundify.mixin.client.world;

import com.soundify.feature.block.RespawnAnchorExplosionTracker;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_4969;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_4969.class)
public class RespawnAnchorUseSoundMarkerMixin {
   @Inject(method = "method_55766", at = @At("HEAD"))
   private void soundify$markPotentialExplosion(
      class_2680 var1, class_1937 var2, class_2338 var3, class_1657 var4, class_3965 var5, CallbackInfoReturnable<class_1269> var6
   ) {
      if (var2.method_8608() && var4 == class_310.method_1551().field_1724 && (Integer)var1.method_11654(class_4969.field_23153) != 0) {
         RespawnAnchorExplosionTracker.mark(var3);
      }
   }
}
