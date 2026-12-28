package com.soundify.mixin.client.audio;

import com.soundify.config.SoundifyConfig;
import com.soundify.sound.ConfiguredPitchSound;
import com.soundify.sound.catalog.CustomSounds;
import com.soundify.sound.replacement.CustomSoundReplacements;
import com.soundify.ui.config.PreviewSound;
import net.minecraft.class_1102;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1102.class)
public abstract class ConfiguredSoundPitchMixin {
   @Unique
   private boolean soundify$pitchMultiplierSampled;
   @Unique
   private float soundify$pitchMultiplier = 1.0F;

   @Inject(method = "method_4782", at = @At("RETURN"), cancellable = true)
   private void soundify$applyPitchConfig(CallbackInfoReturnable<Float> var1) {
      class_1102 var2 = (class_1102)this;
      if (var2.method_4775() != null) {
         if (!(var2 instanceof PreviewSound) && !(var2 instanceof ConfiguredPitchSound)) {
            if (!this.soundify$pitchMultiplierSampled) {
               String var3 = CustomSoundReplacements.volumeSoundId(var2.method_4775());
               if (!CustomSounds.contains(var3)) {
                  return;
               }

               this.soundify$pitchMultiplier = SoundifyConfig.get().samplePitchMultiplier(var3);
               this.soundify$pitchMultiplierSampled = true;
            }

            var1.setReturnValue((Float)var1.getReturnValue() * this.soundify$pitchMultiplier);
         }
      }
   }
}
