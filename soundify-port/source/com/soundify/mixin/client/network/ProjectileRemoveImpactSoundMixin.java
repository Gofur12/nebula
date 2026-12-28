package com.soundify.mixin.client.network;

import com.soundify.feature.combat.CombatSoundHandler;
import com.soundify.feature.item.projectile.EnderPearlImpactSound;
import com.soundify.feature.item.projectile.ProjectileImpactSoundHandler;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.ArrayList;
import net.minecraft.class_1297;
import net.minecraft.class_1665;
import net.minecraft.class_2716;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class ProjectileRemoveImpactSoundMixin {
   @Shadow
   private class_638 field_3699;

   @Inject(
      method = "method_11095",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
         shift = Shift.AFTER
      )
   )
   private void soundify$playProjectileImpactOnRemove(class_2716 var1, CallbackInfo var2) {
      if (this.field_3699 != null) {
         ArrayList var3 = new ArrayList();
         IntListIterator var4 = var1.method_36548().iterator();

         while (var4.hasNext()) {
            int var5 = (Integer)var4.next();
            class_1297 var6 = this.field_3699.method_8469(var5);
            if (var6 != null) {
               var3.add(var6);
            }
         }

         Runnable var7 = () -> {
            for (class_1297 var2x : var3) {
               if (var2x instanceof EnderPearlImpactSound var3x) {
                  var3x.soundify$onServerRemoval();
               }

               if (var2x instanceof class_1665 var4x) {
                  CombatSoundHandler.getInstance().onLocalProjectileImpact(var4x);
               }

               ProjectileImpactSoundHandler.onEntityRemoved(var2x);
            }
         };
         class_310 var8 = class_310.method_1551();
         if (var8.method_18854()) {
            var7.run();
         } else {
            var8.execute(var7);
         }
      }
   }
}
