package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1803;
import net.minecraft.class_1828;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1828.class, class_1803.class})
public class PotionThrowSoundMixin {
   private static final SoundPitch THROW_PITCH = new SoundPitch(0.8F, 1.2F);

   @Redirect(
      method = "method_7836",
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1937;method_43128(Lnet/minecraft/class_1297;DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FF)V"
      )
   )
   private void soundify$cancelVanillaPotionThrow(
      class_1937 var1, class_1297 var2, double var3, double var5, double var7, class_3414 var9, class_3419 var10, float var11, float var12
   ) {
   }

   @Inject(method = "method_7836", at = @At("HEAD"))
   private void soundify$playPotionThrow(class_1937 var1, class_1657 var2, class_1268 var3, CallbackInfoReturnable<class_1269> var4) {
      class_310 var5 = class_310.method_1551();
      if (var1.method_8608() && var2 == var5.field_1724) {
         boolean var6 = this instanceof class_1803;
         String var7 = var6 ? "lingering_potion_throw" : "splash_potion_throw";
         class_3414 var8 = SoundTriggers.get(var7);
         float var9 = THROW_PITCH.applyForSound(var7, THROW_PITCH.next(var1.method_8409()));
         SoundPlayback.playOnEntityConfigured(var2, var8, var6 ? class_3419.field_15254 : class_3419.field_15248, 0.5F, var9);
      }
   }
}
