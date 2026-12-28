package com.soundify.mixin.client.gui;

import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_344;
import net.minecraft.class_512;
import net.minecraft.class_514;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_339.class)
public abstract class WidgetHoverSoundMixin {
   @Shadow
   public boolean field_22763;
   @Unique
   private boolean soundify$wasHovered = false;
   @Shadow
   public boolean field_22764;

   @Unique
   private boolean soundify$isRecipeBookWidget() {
      WidgetHoverSoundMixin var1 = this;
      return var1 instanceof class_514 || var1 instanceof class_512 || var1 instanceof class_344;
   }

   @Shadow
   public abstract boolean method_49606();

   @Inject(method = "method_25394", at = @At("HEAD"))
   private void onRender(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      boolean var6 = this.method_49606();
      if (this.field_22764 && this.field_22763 && var6 && !this.soundify$wasHovered) {
         if (this.soundify$isRecipeBookWidget()) {
            this.soundify$wasHovered = var6;
            return;
         }

         SoundPlayback.playUi(SoundTriggers.get("button_hover"), 1.0F, 1.0F);
      }

      this.soundify$wasHovered = var6;
   }
}
