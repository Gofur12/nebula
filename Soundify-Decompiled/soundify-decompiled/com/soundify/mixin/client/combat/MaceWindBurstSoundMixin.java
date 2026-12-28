package com.soundify.mixin.client.combat;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_243;
import net.minecraft.class_2664;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_634;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class MaceWindBurstSoundMixin {
   @Shadow
   private class_638 field_3699;

   @Inject(method = "method_11124", at = @At("TAIL"))
   private void soundify$onWindBurst(class_2664 var1, CallbackInfo var2) {
      if (this.field_3699 != null
         && var1.comp_2886() != null
         && Float.compare(var1.comp_4594(), 3.5F) == 0
         && ((class_3414)var1.comp_2886().comp_349()).comp_3319().equals(((class_3414)class_3417.field_49044.comp_349()).comp_3319())) {
         class_243 var3 = var1.comp_2883();
         SoundPlayback.playLocalConfigured(
            this.field_3699, var3.method_10216(), var3.method_10214(), var3.method_10215(), "mace_wind_burst", class_3419.field_15248, 1.0F, false
         );
      }
   }
}
