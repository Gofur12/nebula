package com.soundify.mixin.client.audio;

import com.soundify.config.SoundifyConfig;
import com.soundify.sound.catalog.CustomSounds;
import com.soundify.sound.replacement.CustomSoundReplacements;
import com.soundify.ui.config.PreviewSound;
import net.minecraft.class_1102;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1102.class)
public abstract class ConfiguredSoundVolumeMixin {
   @Inject(method = "method_4781", at = @At("RETURN"), cancellable = true)
   private void soundify$applyVolumeConfig(CallbackInfoReturnable<Float> var1) {
      class_1102 var2 = (class_1102)this;
      if (var2.method_4775() != null) {
         if (var2 instanceof PreviewSound) {
            return;
         }

         float var3 = (Float)var1.getReturnValue();
         String var4 = CustomSoundReplacements.volumeSoundId(var2.method_4775());
         if (!CustomSounds.contains(var4)) {
            return;
         }

         float var5 = SoundifyConfig.get().getVolumeMultiplier(var4);
         var1.setReturnValue(var3 * var5);
      }
   }
}
