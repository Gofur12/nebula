package com.soundify.mixin.client.inventory;

import com.soundify.feature.inventory.HotbarSelectSoundHandler;
import com.soundify.feature.item.bow.BowUseSoundState;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1661.class)
public abstract class HotbarSelectionSoundMixin {
   @Shadow
   public class_1657 field_7546;
   @Unique
   private int soundify$lastSlot = -1;

   @Shadow
   public abstract class_1799 method_5438(int var1);

   @Unique
   private void soundify$playSlotChangeSound() {
      if (this.field_7546 instanceof class_746 var1) {
         class_1661 var5 = (class_1661)this;
         int var3 = var5.method_67532();
         if (var3 != this.soundify$lastSlot) {
            this.soundify$lastSlot = var3;
            class_1799 var4 = var5.method_5438(var3);
            if (!var4.method_7960()) {
               HotbarSelectSoundHandler.playItemSelectSound(var1, var4);
            }
         }
      }
   }

   @Shadow
   public abstract int method_67532();

   @Inject(method = "method_61496(I)V", at = @At("HEAD"))
   private void soundify$markBowUseCancelledBySlotSwitch(int var1, CallbackInfo var2) {
      if (this.field_7546 instanceof class_746 var3
         && var1 != this.method_67532()
         && var3.method_6115()
         && var3.method_6058() == class_1268.field_5808
         && var3.method_76694().method_31574(class_1802.field_8102)) {
         BowUseSoundState.markHotbarSwapCancel();
      }
   }

   @Inject(method = "method_5447", at = @At("HEAD"))
   private void onSetStack(int var1, class_1799 var2, CallbackInfo var3) {
      if (this.field_7546 instanceof class_746 && var1 == this.method_67532()) {
         class_1799 var4 = this.method_5438(var1);
         if (!var2.method_7960() && !class_1799.method_7984(var4, var2)) {
            HotbarSelectSoundHandler.playItemSelectSound(this.field_7546, var2);
         }
      }
   }

   @Inject(method = "method_61496(I)V", at = @At("TAIL"))
   private void onSetSelectedSlot(int var1, CallbackInfo var2) {
      this.soundify$playSlotChangeSound();
   }
}
