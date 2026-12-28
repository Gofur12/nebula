package com.soundify.mixin.client.combat;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1282;
import net.minecraft.class_1309;
import net.minecraft.class_638;
import net.minecraft.class_8103;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1309.class)
public class EntityExplosionDeathSoundMixin {
   @Unique
   private boolean soundify$playedExplosionDeath;

   @Inject(method = "method_5711", at = @At("HEAD"))
   private void soundify$onExplosionDeath(byte var1, CallbackInfo var2) {
      class_1309 var3 = (class_1309)this;
      if (var1 == 3 && !this.soundify$playedExplosionDeath && var3.method_73183() instanceof class_638 var4) {
         class_1282 var6 = var3.method_6081();
         if (var6 != null && var6.method_48789(class_8103.field_42249)) {
            this.soundify$playedExplosionDeath = true;
            SoundPlayback.playLocalConfigured(
               var4, var3.method_23317(), var3.method_23318(), var3.method_23321(), "entity_explosion_death", var3.method_5634(), 1.0F, false
            );
         }
      }
   }
}
