package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1819;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1309.class)
public class ShieldRaiseSoundMixin {
   @Unique
   private static final SoundPitch soundify$shieldPitch = new SoundPitch("shield_use");

   @Inject(method = "method_6019", at = @At("HEAD"))
   private void soundify$playShieldRaiseSound(class_1268 var1, CallbackInfo var2) {
      class_1309 var3 = (class_1309)this;
      class_310 var4 = class_310.method_1551();
      if (var3 instanceof class_1657 var5 && var5 == var4.field_1724 && var3.method_73183().method_8608() && !var3.method_6115()) {
         class_1799 var6 = var3.method_5998(var1);
         if (!var6.method_7960() && var6.method_7909() instanceof class_1819) {
            float var7 = soundify$shieldPitch.next();
            SoundPlayback.playOnPlayerConfigured(var5, SoundTriggers.get("shield_use"), 0.8F, var7);
         }
      }
   }
}
