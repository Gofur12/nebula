package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_12123;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1309.class)
public class SpearUseEndSoundMixin {
   private boolean soundify$spearEndPlayed;

   @Inject(method = "method_5773", at = @At("TAIL"))
   private void soundify$playSpearEndSound(CallbackInfo var1) {
      class_1309 var2 = (class_1309)this;
      if (var2 instanceof class_1657 var3 && var2.method_73183().method_8608() && var3 == class_310.method_1551().field_1724) {
         if (var3.method_6115() && var3.method_6030().method_57826(class_9334.field_63632)) {
            class_12123 var4 = (class_12123)var3.method_6030().method_58694(class_9334.field_63632);
            if (!this.soundify$spearEndPlayed && var4 != null && var3.method_6048() >= var4.method_75228()) {
               SoundPlayback.playOnPlayerConfigured(var3, "spear_end", 1.0F);
               this.soundify$spearEndPlayed = true;
            }
         } else {
            this.soundify$spearEndPlayed = false;
         }
      }
   }
}
