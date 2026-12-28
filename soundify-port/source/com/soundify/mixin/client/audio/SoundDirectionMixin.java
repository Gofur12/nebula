package com.soundify.mixin.client.audio;

import com.soundify.sound.DirectionalSoundInstance;
import com.soundify.sound.SoundPlaybackMetadata;
import com.soundify.sound.catalog.CustomSounds;
import net.minecraft.class_1102;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_1113.class_1114;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(class_1102.class)
public abstract class SoundDirectionMixin implements DirectionalSoundInstance {
   @Shadow
   @Final
   protected class_2960 field_5448;
   @Shadow
   protected double field_5439;
   @Shadow
   protected class_1114 field_5440;
   @Shadow
   protected double field_5450;
   @Shadow
   protected boolean field_18936;
   @Shadow
   protected double field_5449;

   @Override
   public void soundify$applyDirection() {
      CustomSounds.SoundEntry var1 = SoundPlaybackMetadata.entry(this.field_5448);
      if (var1 != null && !var1.vanilla()) {
         if (!var1.direction()) {
            this.field_18936 = true;
            this.field_5440 = class_1114.field_5478;
            this.field_5439 = this.field_5450 = this.field_5449 = 0.0;
         } else {
            if (this.field_18936) {
               class_243 var2 = class_310.method_1551().field_1773.method_19418().method_71156();
               this.field_5439 = var2.field_1352;
               this.field_5450 = var2.field_1351;
               this.field_5449 = var2.field_1350;
            }

            this.field_18936 = false;
            this.field_5440 = class_1114.field_5476;
         }
      }
   }
}
