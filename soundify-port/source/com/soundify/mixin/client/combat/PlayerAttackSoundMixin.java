package com.soundify.mixin.client.combat;

import com.soundify.feature.combat.CombatSoundHandler;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_636.class)
public class PlayerAttackSoundMixin {
   @Inject(method = "method_2918", at = @At("HEAD"))
   private void onAttackEntity(class_1657 var1, class_1297 var2, CallbackInfo var3) {
      if (var2 != null) {
         CombatSoundHandler.getInstance().onAttackEntity(var1, var2);
      }
   }
}
