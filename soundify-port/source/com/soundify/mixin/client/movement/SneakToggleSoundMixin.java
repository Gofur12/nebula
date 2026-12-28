package com.soundify.mixin.client.movement;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_304.class)
public abstract class SneakToggleSoundMixin {
   @Unique
   private static final SoundPitch soundify$standPitch = new SoundPitch("stand");
   @Unique
   private static final SoundPitch soundify$sneakPitch = new SoundPitch("sneak");

   @Unique
   private void soundify$playSneakSound(class_746 var1, String var2) {
      SoundPitch var3 = "stand".equals(var2) ? soundify$standPitch : soundify$sneakPitch;
      float var4 = var3.next(var1.method_73183().method_8409());
      SoundPlayback.playUiConfigured(var2, var4, 0.3F);
   }

   @Inject(method = "method_23481", at = @At("HEAD"))
   private void soundify$playSneakToggleSound(boolean var1, CallbackInfo var2) {
      class_304 var3 = (class_304)this;
      class_310 var4 = class_310.method_1551();
      if (var4 != null && var4.field_1690 != null && var3 == var4.field_1690.field_1832 && var3.method_1434() != var1) {
         class_746 var5 = var4.field_1724;
         if (var5 != null && var5.method_73183() != null) {
            this.soundify$playSneakSound(var5, var1 ? "sneak" : "stand");
         }
      }
   }
}
