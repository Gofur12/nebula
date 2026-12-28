package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1781;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1781.class)
public class FireworkRocketUseSoundMixin {
   @Unique
   private static void soundify$playForLocalPlayer(class_1937 var0, class_1657 var1) {
      if (var0.method_8608() && var1 == class_310.method_1551().field_1724) {
         SoundPlayback.playOnPlayerConfigured(var1, "firework_use", 0.8F);
      }
   }

   @Inject(method = "method_7836", at = @At("RETURN"))
   private void soundify$playElytraBoostSound(class_1937 var1, class_1657 var2, class_1268 var3, CallbackInfoReturnable<class_1269> var4) {
      if (var4.getReturnValue() == class_1269.field_5812) {
         soundify$playForLocalPlayer(var1, var2);
      }
   }

   @Inject(method = "method_7884", at = @At("RETURN"))
   private void soundify$playLaunchSound(class_1838 var1, CallbackInfoReturnable<class_1269> var2) {
      class_1657 var3 = var1.method_8036();
      if (var2.getReturnValue() == class_1269.field_5812 && var3 != null) {
         soundify$playForLocalPlayer(var1.method_8045(), var3);
      }
   }
}
