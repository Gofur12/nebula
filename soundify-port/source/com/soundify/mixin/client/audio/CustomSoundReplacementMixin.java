package com.soundify.mixin.client.audio;

import com.soundify.resource.RemoteResourcePack;
import com.soundify.security.LoginStateManager;
import com.soundify.sound.replacement.ReplacementEventRegistry;
import net.minecraft.class_1144;
import net.minecraft.class_3300;
import net.minecraft.class_3695;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1144.class)
public abstract class CustomSoundReplacementMixin {
   @Inject(method = "method_18180(Lnet/minecraft/class_3300;Lnet/minecraft/class_3695;)Lnet/minecraft/class_1144$class_4009;", at = @At("RETURN"))
   private void soundify$addCustomSoundReplacements(class_3300 var1, class_3695 var2, CallbackInfoReturnable<Object> var3) {
      SoundManagerPreparationsAccessor var4 = (SoundManagerPreparationsAccessor)var3.getReturnValue();
      if (!LoginStateManager.usesLocalResources()) {
         RemoteResourcePack.applyTo(var4.soundify$getSoundCache(), var4::soundify$handleRegistration);
      }

      ReplacementEventRegistry.applyTo(var4.soundify$getSoundCache(), var4::soundify$handleRegistration);
   }
}
