package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1771;
import net.minecraft.class_1779;
import net.minecraft.class_1823;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1771.class, class_1823.class, class_1779.class})
public class ProjectileThrowSoundMixin {
   private String soundId() {
      ProjectileThrowSoundMixin var1 = this;
      if (var1 instanceof class_1771) {
         return "egg_throw";
      } else {
         return var1 instanceof class_1823 ? "snowball_throw" : "xp_bottle_throw";
      }
   }

   @Redirect(
      method = "method_7836",
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1937;method_43128(Lnet/minecraft/class_1297;DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FF)V"
      )
   )
   private void soundify$cancelVanillaProjectileThrow(
      class_1937 var1, class_1297 var2, double var3, double var5, double var7, class_3414 var9, class_3419 var10, float var11, float var12
   ) {
   }

   @Inject(method = "method_7836", at = @At("HEAD"))
   private void soundify$playProjectileThrow(class_1937 var1, class_1657 var2, class_1268 var3, CallbackInfoReturnable<?> var4) {
      class_310 var5 = class_310.method_1551();
      if (var1.method_8608() && var2 == var5.field_1724) {
         String var6 = this.soundId();
         class_3414 var7 = SoundTriggers.get(var6);
         SoundPlayback.playOnEntityConfigured(var2, var7, class_3419.field_15248, 0.5F, SoundPlayback.applyConfiguredPitch(var6, 1.0F));
      }
   }
}
