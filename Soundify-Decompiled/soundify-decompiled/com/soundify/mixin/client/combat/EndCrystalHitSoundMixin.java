package com.soundify.mixin.client.combat;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1657.class)
public class EndCrystalHitSoundMixin {
   @Inject(method = "method_75200", at = @At("HEAD"))
   private void soundify$playCrystalHitSound(class_1297 var1, boolean var2, boolean var3, boolean var4, boolean var5, float var6, CallbackInfo var7) {
      class_1657 var8 = (class_1657)this;
      if (var8 == class_310.method_1551().field_1724 && var8.method_73183() instanceof class_638 var9 && var1 instanceof class_1511) {
         SoundPlayback.playLocalConfigured(
            var9, var1.method_23317(), var1.method_23318(), var1.method_23321(), "end_crystal_hit", class_3419.field_15248, 1.0F, false
         );
      }
   }
}
