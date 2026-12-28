package com.soundify.mixin.client.gui;

import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_185;
import net.minecraft.class_189;
import net.minecraft.class_3414;
import net.minecraft.class_367;
import net.minecraft.class_8779;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_367.class)
public abstract class AdvancementToastSoundMixin {
   @Final
   @Shadow
   private class_8779 field_2205;

   @Inject(method = "method_66530", at = @At("RETURN"), cancellable = true)
   private void soundify$greenAdvancementSound(CallbackInfoReturnable<class_3414> var1) {
      if (var1.getReturnValue() == null) {
         class_185 var2 = (class_185)this.field_2205.comp_1920().comp_1913().orElse(null);
         if (var2 != null && (var2.method_815() == class_189.field_1254 || var2.method_815() == class_189.field_1249)) {
            var1.setReturnValue(SoundTriggers.get("advancement"));
         }
      }
   }
}
