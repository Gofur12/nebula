package com.soundify.mixin.client.gui;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.soundify.client.SoundifyClient;
import com.soundify.feature.gui.SoundifyMenuButton;
import net.minecraft.class_2561;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_7919;
import net.minecraft.class_8662;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_442.class)
public abstract class TitleScreenMixin extends class_437 {
   @Shadow
   protected abstract int getHorizontalPosition(int var1, int var2, int var3);

   @Inject(method = "method_25426", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = Shift.AFTER))
   @Definition(id = "numberOfButtons", local = @Local(type = int.class, name = "numberOfButtons"))
   @Expression("numberOfButtons = ?")
   private void soundify$reserveConfigButton(CallbackInfo var1, @Local(name = "numberOfButtons") LocalIntRef var2) {
      var2.set(var2.get() + 1);
   }

   private TitleScreenMixin(class_2561 var1) {
      super(var1);
   }

   @Inject(method = "method_25426", at = @At("TAIL"))
   private void soundify$addConfigButton(
      CallbackInfo var1, @Local(name = "currentButton") int var2, @Local(name = "numberOfButtons") int var3, @Local(name = "accessibility") class_8662 var4
   ) {
      SoundifyMenuButton var5 = new SoundifyMenuButton(
         this.getHorizontalPosition(var2 + 1, var3, 20), var4.method_46427(), var1x -> SoundifyClient.openConfig(this)
      );
      var5.method_47400(class_7919.method_47407(class_2561.method_43470("Soundify Config")));
      this.method_37063(var5);
   }

   @WrapOperation(method = "method_25426", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_442;getHorizontalPosition(III)I"))
   private int soundify$positionIcon(class_442 var1, int var2, int var3, int var4, Operation<Integer> var5, @Local(name = "numberOfButtons") int var6) {
      return (Integer)var5.call(new Object[]{var1, var2, var6, var4});
   }
}
