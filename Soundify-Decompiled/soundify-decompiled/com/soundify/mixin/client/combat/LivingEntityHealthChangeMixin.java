package com.soundify.mixin.client.combat;

import com.soundify.feature.combat.CombatSoundHandler;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1309.class)
public abstract class LivingEntityHealthChangeMixin {
   @Shadow
   public abstract float method_6032();

   @Shadow
   public abstract float method_6067();

   @Inject(method = "method_6033", at = @At("HEAD"))
   private void soundify$onSetHealth(float var1, CallbackInfo var2) {
      class_1309 var3 = (class_1309)this;
      if (this.soundify$shouldTrack(var3)) {
         float var4 = this.method_6032() - var1;
         if (var4 > 0.01F) {
            CombatSoundHandler.getInstance().onEntityHealthChanged(var3, var4, var1);
         }
      }
   }

   @Inject(method = "method_6073", at = @At("HEAD"))
   private void soundify$onSetAbsorptionAmount(float var1, CallbackInfo var2) {
      class_1309 var3 = (class_1309)this;
      if (this.soundify$shouldTrack(var3)) {
         float var4 = this.method_6067() - var1;
         if (var4 > 0.01F) {
            CombatSoundHandler.getInstance().onEntityHealthChanged(var3, var4, var3.method_6032());
         }
      }
   }

   private boolean soundify$shouldTrack(class_1309 var1) {
      if (var1 != null && var1.method_73183() != null && var1.method_73183().method_8608()) {
         try {
            var1.method_5628();
         } catch (Throwable var3) {
            return false;
         }

         class_746 var2 = class_310.method_1551().field_1724;
         return var2 != null && var1 != var2;
      } else {
         return false;
      }
   }
}
