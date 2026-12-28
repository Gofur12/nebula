package com.soundify.mixin.client.server;

import com.soundify.feature.bedwars.BedwarsSoundConditions;
import com.soundify.sound.SoundPlayback;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1541;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(class_638.class)
public class BedwarsTntTimerSoundMixin {
   @Unique
   private static final double MAX_TNT_DISTANCE_SQ = 256.0;

   @Inject(method = "method_53875", at = @At("RETURN"))
   private void soundify$playTimerOnTntSpawn(class_1297 var1, CallbackInfo var2) {
      if (var1 instanceof class_1541 var3) {
         class_638 var4 = (class_638)this;
         class_746 var5 = class_310.method_1551().field_1724;
         if (BedwarsSoundConditions.canPlayBedwarsSounds(var5, var4)) {
            if (!(var5.method_5858(var3) > 256.0)) {
               SoundPlayback.playLocalConfigured(
                  var4, var3.method_23317(), var3.method_23318(), var3.method_23321(), "timer", class_3419.field_15245, 1.0F, false
               );
            }
         }
      }
   }
}
