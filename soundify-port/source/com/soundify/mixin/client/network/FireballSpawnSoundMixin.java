package com.soundify.mixin.client.network;

import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1299;
import net.minecraft.class_2604;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_634;
import net.minecraft.class_7923;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class FireballSpawnSoundMixin {
   @Inject(method = "method_11112", at = @At("TAIL"))
   private void onSpawnPacket(class_2604 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3.field_1687 != null && var3.field_1724 != null) {
         double var4 = var1.method_11175();
         double var6 = var1.method_11174();
         double var8 = var1.method_11176();
         class_1299 var10 = var1.method_11169();
         String var11 = class_1299.method_5890(var10).method_12832();
         if ("fireball".equals(var11)) {
            double var12 = Math.sqrt(var3.field_1724.method_5649(var4, var6, var8));
            float var14 = 16.0F;
            float var15 = Math.max(0.1F, 1.0F - (float)(var12 / var14));
            var3.field_1687
               .method_60511(
                  var3.field_1724,
                  var4,
                  var6,
                  var8,
                  class_7923.field_41172.method_47983(SoundTriggers.get("fireball_spawn")),
                  class_3419.field_15251,
                  var15,
                  1.0F
               );
         }
      }
   }
}
