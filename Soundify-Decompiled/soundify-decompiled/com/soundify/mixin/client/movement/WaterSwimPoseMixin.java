package com.soundify.mixin.client.movement;

import com.soundify.feature.movement.WaterSwimSoundHandler;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_4050;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1297.class)
public class WaterSwimPoseMixin {
   @Unique
   private class_4050 soundify$previousPose;

   @Inject(method = "method_18380", at = @At("TAIL"))
   private void soundify$playWaterSwimStartSound(class_4050 var1, CallbackInfo var2) {
      class_1297 var3 = (class_1297)this;
      if (this.soundify$previousPose != class_4050.field_18079
         && var1 == class_4050.field_18079
         && var3 instanceof class_746 var4
         && var4 == class_310.method_1551().field_1724
         && var4.method_5799()) {
         WaterSwimSoundHandler.onWaterSwimmingStarted(var4);
      }

      this.soundify$previousPose = null;
   }

   @Inject(method = "method_18380", at = @At("HEAD"))
   private void soundify$capturePreviousPose(class_4050 var1, CallbackInfo var2) {
      this.soundify$previousPose = ((class_1297)this).method_18376();
   }
}
