package com.soundify.mixin.client.combat;

import com.soundify.feature.item.crossbow.FireworkCrossbowSoundTracker;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import net.minecraft.class_677.class_681;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_681.class)
public class FireworkBlastSoundReplacementMixin {
   @Unique
   private boolean soundify$isFireworkBlastSound(class_3414 var1) {
      return var1 == class_3417.field_14917 || var1 == class_3417.field_15090 || var1 == class_3417.field_15188 || var1 == class_3417.field_14612;
   }

   @Redirect(
      method = "method_3070",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_638;method_8486(DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FFZ)V")
   )
   private void soundify$replaceCrossbowFireworkBlast(
      class_638 var1, double var2, double var4, double var6, class_3414 var8, class_3419 var9, float var10, float var11, boolean var12
   ) {
      if (this.soundify$isFireworkBlastSound(var8) && FireworkCrossbowSoundTracker.consumeFireworkBlast(class_310.method_1551(), var2, var4, var6)) {
         SoundPlayback.playLocalConfigured(
            var1, var2, var4, var6, SoundTriggers.get("firework_impact"), var9, var10, SoundPlayback.applyConfiguredPitch("firework_impact", var11), var12
         );
      } else {
         var1.method_8486(var2, var4, var6, var8, var9, var10, var11, var12);
      }
   }
}
