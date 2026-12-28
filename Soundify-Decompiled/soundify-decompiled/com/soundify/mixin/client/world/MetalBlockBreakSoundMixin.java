package com.soundify.mixin.client.world;

import com.soundify.feature.block.MetalBlockBreakSoundTargets;
import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import net.minecraft.class_9959;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(class_9959.class)
public class MetalBlockBreakSoundMixin {
   @Unique
   private static final SoundPitch soundify$metalDigPitch = new SoundPitch("metal_dig");

   @Redirect(
      method = "method_62194",
      slice = @Slice(
         from = @At(value = "INVOKE", target = "Lnet/minecraft/class_2248;method_9531(I)Lnet/minecraft/class_2680;", ordinal = 0),
         to = @At(value = "INVOKE", target = "Lnet/minecraft/class_638;method_31595(Lnet/minecraft/class_2338;Lnet/minecraft/class_2680;)V")
      ),
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_638;method_45446(Lnet/minecraft/class_2338;Lnet/minecraft/class_3414;Lnet/minecraft/class_3419;FFZ)V"
      )
   )
   private void soundify$replaceMetalBlockBreakSound(
      class_638 var1, class_2338 var2, class_3414 var3, class_3419 var4, float var5, float var6, boolean var7, int var8, class_2338 var9, int var10
   ) {
      if (var8 != 2001) {
         var1.method_45446(var2, var3, var4, var5, var6, var7);
      } else {
         class_2680 var11 = class_2248.method_9531(var10);
         if (MetalBlockBreakSoundTargets.isTargetBlock(var11)) {
            float var12 = soundify$metalDigPitch.next(var1.method_8409());
            SoundPlayback.playLocalConfigured(
               var1, var2.method_10263(), var2.method_10264(), var2.method_10260(), SoundTriggers.get("metal_dig"), var4, var5, var12, var7
            );
         } else {
            var1.method_45446(var2, var3, var4, var5, var6, var7);
         }
      }
   }
}
