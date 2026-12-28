package com.soundify.mixin.client.network;

import com.soundify.feature.combat.CombatSoundHandler;
import net.minecraft.class_1309;
import net.minecraft.class_2663;
import net.minecraft.class_634;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class EntityDeathPacketMixin {
   @Shadow
   private class_638 field_3699;
   private static final byte DEATH_EVENT_STATUS = 3;

   @Inject(
      method = "method_11148",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
         shift = Shift.AFTER
      )
   )
   private void soundify$onEntityDeathPacket(class_2663 var1, CallbackInfo var2) {
      if (this.field_3699 != null && var1.method_11470() == 3) {
         if (var1.method_11469(this.field_3699) instanceof class_1309 var4) {
            CombatSoundHandler.getInstance().onEntityDeathPacket(var4);
         }
      }
   }
}
