package com.soundify.mixin.client.server;

import com.soundify.feature.bedwars.BedwarsSoundConditions;
import com.soundify.sound.SoundPlayback;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2244;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_3965;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(class_638.class)
public class BedwarsBedBreakSoundMixin {
   @Inject(method = "method_8413", at = @At("HEAD"))
   private void soundify$playBedDigOnBedBreak(class_2338 var1, class_2680 var2, class_2680 var3, int var4, CallbackInfo var5) {
      if (var2.method_26204() instanceof class_2244 && !(var3.method_26204() instanceof class_2244)) {
         class_638 var6 = (class_638)this;
         class_310 var7 = class_310.method_1551();
         class_746 var8 = var7.field_1724;
         if (BedwarsSoundConditions.canPlayBedwarsSounds(var8, var6)) {
            class_239 var9 = var7.field_1765;
            if (var9 != null && var9.method_17783() == class_240.field_1332) {
               if (((class_3965)var9).method_17777().equals(var1)) {
                  SoundPlayback.playLocalConfigured(
                     var6, var8.method_23317(), var8.method_23318(), var8.method_23321(), "bed_dig", class_3419.field_15245, 1.0F, false
                  );
               }
            }
         }
      }
   }
}
