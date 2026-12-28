package com.soundify.mixin.client.combat;

import com.soundify.feature.combat.CombatSoundHandler;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_310.class)
public class PlayerSwingSoundMixin {
   @Inject(method = "method_1536", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_746;method_7350()V", shift = Shift.BEFORE))
   private void soundify$onAirAttack(CallbackInfoReturnable<Boolean> var1) {
      this.soundify$onLocalPlayerSwing();
   }

   private void soundify$onLocalPlayerSwing() {
      CombatSoundHandler.getInstance().onLocalPlayerSwing();
   }

   @Inject(
      method = "method_1536",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_636;method_2918(Lnet/minecraft/class_1657;Lnet/minecraft/class_1297;)V", shift = Shift.BEFORE)
   )
   private void soundify$onEntityAttack(CallbackInfoReturnable<Boolean> var1) {
      this.soundify$onLocalPlayerSwing();
   }
}
