package com.soundify.mixin.client.gui;

import com.soundify.sound.SoundPlayback;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_266;
import net.minecraft.class_269;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3419;
import net.minecraft.class_355;
import net.minecraft.class_1113.class_1114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_355.class)
public class TabListOpenSoundMixin {
   @Unique
   private static boolean soundify$soundPlayed = false;
   @Shadow
   private boolean field_2158;

   @Inject(method = "method_1919", at = @At("HEAD"))
   private void onRender(class_332 var1, int var2, class_269 var3, class_266 var4, CallbackInfo var5) {
      if (!soundify$soundPlayed) {
         SoundPlayback.playInstance(
            new class_1109(
               class_2960.method_60655("soundify-reborn", "tab_open"),
               class_3419.field_61058,
               1.0F,
               1.0F,
               class_1113.method_43221(),
               false,
               0,
               class_1114.field_5478,
               0.0,
               0.0,
               0.0,
               true
            )
         );
         soundify$soundPlayed = true;
      }
   }

   @Inject(method = "method_1921", at = @At("HEAD"))
   private void onSetVisible(boolean var1, CallbackInfo var2) {
      if (!var1) {
         soundify$soundPlayed = false;
      }
   }
}
