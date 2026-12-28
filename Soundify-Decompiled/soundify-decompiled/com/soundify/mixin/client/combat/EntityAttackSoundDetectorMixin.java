package com.soundify.mixin.client.combat;

import com.soundify.feature.combat.CombatSoundHandler;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1297.class)
public class EntityAttackSoundDetectorMixin {
   @Inject(method = "method_5783(Lnet/minecraft/class_3414;FF)V", at = @At("HEAD"), require = 0)
   private void onPlaySound(class_3414 var1, float var2, float var3, CallbackInfo var4) {
      class_1297 var5 = (class_1297)this;
      if (var5.method_73183().method_8608() && var1 != null) {
         class_310 var6 = class_310.method_1551();
         if (var6.field_1687 != null && var6.field_1724 != null) {
            String var7 = var1.comp_3319().toString();
            CombatSoundHandler.getInstance().onEntityHurtSound(var5.method_5628(), var7);
         }
      }
   }
}
