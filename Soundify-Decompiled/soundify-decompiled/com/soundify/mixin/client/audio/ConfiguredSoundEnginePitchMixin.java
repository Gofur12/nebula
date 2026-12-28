package com.soundify.mixin.client.audio;

import com.soundify.config.SoundifyConfig;
import com.soundify.sound.catalog.CustomSounds;
import com.soundify.sound.replacement.CustomSoundReplacements;
import net.minecraft.class_1113;
import net.minecraft.class_1140;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1140.class)
public abstract class ConfiguredSoundEnginePitchMixin {
   @Inject(method = "method_4849", at = @At("RETURN"), cancellable = true)
   private void soundify$allowConfiguredPitchRange(class_1113 var1, CallbackInfoReturnable<Float> var2) {
      if (var1 != null && var1.method_4775() != null) {
         String var3 = CustomSoundReplacements.volumeSoundId(var1.method_4775());
         if (CustomSounds.contains(var3) && SoundifyConfig.get().hasPitchOverride(var3)) {
            float var4 = var1.method_4782();
            var2.setReturnValue(Math.max(0.0F, Math.min(2.0F, var4)));
         }
      }
   }
}
