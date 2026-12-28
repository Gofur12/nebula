package com.soundify.mixin.client.item;

import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1109;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_481;
import net.minecraft.class_490;
import net.minecraft.class_492;
import net.minecraft.class_5819;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_310.class)
public abstract class CompassMenuSoundMixin {
   @Unique
   private static final long DELAY = 100000000L;
   @Unique
   private boolean soundify$hasPlayed;
   @Unique
   private long soundify$lastPlayTime = 0L;

   @Unique
   private void playCompassSound() {
      class_310 var1 = class_310.method_1551();
      SoundPlayback.playInstance(new class_1109(SoundTriggers.get("compass_use"), class_3419.field_15248, 1.0F, 1.0F, class_5819.method_43047(), 0.0, 0.0, 0.0));
   }

   public CompassMenuSoundMixin() {
      this.soundify$hasPlayed = false;
   }

   @Inject(method = "method_1507", at = @At("TAIL"))
   private void onCompassGuiOpen(class_437 var1, CallbackInfo var2) {
      class_310 var3 = class_310.method_1551();
      if (var3.field_1724 != null && var3.field_1687 != null) {
         if (var1 == null) {
            this.soundify$hasPlayed = false;
         } else if (!(var1 instanceof class_490) && !(var1 instanceof class_481) && !(var1 instanceof class_492)) {
            if (var1 instanceof class_465) {
               class_1799 var4 = var3.field_1724.method_6047();
               if (!var4.method_7960()
                  && (var4.method_7909() == class_1802.field_8251 || var4.method_7909() == class_1802.field_38747)
                  && !this.soundify$hasPlayed) {
                  long var5 = System.nanoTime();
                  if (var5 - this.soundify$lastPlayTime >= 100000000L) {
                     this.playCompassSound();
                     this.soundify$lastPlayTime = var5;
                     this.soundify$hasPlayed = true;
                  }
               }
            }
         }
      }
   }
}
