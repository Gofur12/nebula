package com.soundify.mixin.client.combat;

import com.soundify.feature.combat.CombatSoundHandler;
import com.soundify.feature.item.arrow.LocalArrowEntityImpactTracker;
import net.minecraft.class_1297;
import net.minecraft.class_1665;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_8143;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class ProjectileDamagePacketMixin {
   @Inject(
      method = "method_49034",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
         shift = Shift.AFTER
      )
   )
   private void soundify$confirmLocalProjectileDamage(class_8143 var1, CallbackInfo var2) {
      CombatSoundHandler.getInstance().onLocalProjectileDamageConfirmed(var1.comp_1270(), var1.comp_1267());
      class_310 var3 = class_310.method_1551();
      if (var3.field_1687 != null) {
         CombatSoundHandler.getInstance().onSpearDamageConfirmed(var1.comp_1267(), var1.comp_1270(), var1.method_49071(var3.field_1687));
         class_1297 var4 = var3.field_1687.method_8469(var1.comp_1270());
         class_1297 var5 = var3.field_1687.method_8469(var1.comp_1267());
         if (var4 instanceof class_1665 var6 && var5 != null) {
            LocalArrowEntityImpactTracker.record(var6, var5);
         }
      }
   }
}
