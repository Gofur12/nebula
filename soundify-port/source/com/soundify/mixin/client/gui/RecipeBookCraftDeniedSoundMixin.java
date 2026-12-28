package com.soundify.mixin.client.gui;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_10298;
import net.minecraft.class_507;
import net.minecraft.class_516;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_507.class)
public abstract class RecipeBookCraftDeniedSoundMixin {
   @Inject(method = "method_62889", at = @At("HEAD"))
   private void soundify$playForMissingIngredients(class_516 var1, class_10298 var2, boolean var3, CallbackInfoReturnable<Boolean> var4) {
      if (!var1.method_2653(var2)) {
         SoundPlayback.playUiConfigured("craft_denied", SoundPlayback.applyConfiguredPitch("craft_denied", 1.0F), 0.8F);
      }
   }
}
