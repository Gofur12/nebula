package com.soundify.mixin.client.inventory;

import com.soundify.feature.inventory.InventoryInteractionSounds;
import com.soundify.feature.inventory.InventorySoundHandler;
import com.soundify.feature.inventory.QuickCraftSoundFeedback;
import net.minecraft.class_11909;
import net.minecraft.class_1703;
import net.minecraft.class_1735;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_465.class)
public abstract class ContainerDragSoundMixin implements QuickCraftSoundFeedback {
   @Shadow
   protected boolean field_2794;
   @Final
   @Shadow
   protected class_1703 field_2797;
   @Unique
   private boolean soundify$dragPreview;
   @Shadow
   private int field_2790;

   @Inject(method = "method_25406(Lnet/minecraft/class_11909;)Z", at = @At("RETURN"))
   private void soundify$finishDrag(class_11909 var1, CallbackInfoReturnable<Boolean> var2) {
      this.soundify$dragPreview = false;
   }

   @Inject(method = "method_25402(Lnet/minecraft/class_11909;Z)Z", at = @At("HEAD"))
   private void soundify$startClick(class_11909 var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      this.soundify$dragPreview = false;
   }

   @Invoker("method_64240")
   protected abstract class_1735 soundify$getHoveredSlot(double var1, double var3);

   @Inject(
      method = "method_25403(Lnet/minecraft/class_11909;DD)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_465;method_2379()V", shift = Shift.AFTER)
   )
   private void soundify$onSlotAdded(class_11909 var1, double var2, double var4, CallbackInfoReturnable<Boolean> var6) {
      if (this.field_2794 && (this.field_2790 == 0 || this.field_2790 == 1)) {
         class_1735 var7 = this.soundify$getHoveredSlot(var1.comp_4798(), var1.comp_4799());
         if (var7 == null || var7.method_7677().method_7947() >= var7.method_7676(this.field_2797.method_34255())) {
            return;
         }

         this.soundify$dragPreview = true;
         InventorySoundHandler.getInstance().playInteraction(InventoryInteractionSounds.Sound.DISTRIBUTE);
      }
   }

   @Inject(method = "method_25432", at = @At("HEAD"))
   private void soundify$closeScreen(CallbackInfo var1) {
      this.soundify$dragPreview = false;
   }

   @Override
   public boolean soundify$hasDragPreview() {
      return this.soundify$dragPreview;
   }
}
