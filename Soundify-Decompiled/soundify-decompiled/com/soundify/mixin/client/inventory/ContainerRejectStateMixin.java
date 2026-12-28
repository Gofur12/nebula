package com.soundify.mixin.client.inventory;

import com.soundify.feature.inventory.RejectSoundHandler;
import net.minecraft.class_1703;
import net.minecraft.class_1706;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1703.class)
public class ContainerRejectStateMixin {
   @Unique
   private boolean soundify$wasAccepting;
   @Unique
   private boolean soundify$wasRejecting;

   @Inject(method = "method_7606", at = @At("RETURN"))
   private void soundify$playRejectWhenDataRejects(int var1, int var2, CallbackInfo var3) {
      this.soundify$updateRejectState();
   }

   @Unique
   private boolean soundify$isRejecting(class_1703 var1) {
      return var1 instanceof class_1706 var2 ? RejectSoundHandler.isAnvilRejected(var2) : false;
   }

   @Unique
   private void soundify$updateRejectState() {
      class_1703 var1 = (class_1703)this;
      class_310 var2 = class_310.method_1551();
      if (var2.field_1724 != null && var2.field_1724.field_7512 == var1) {
         boolean var3 = this.soundify$isRejecting(var1);
         if (var3 && !this.soundify$wasRejecting) {
            RejectSoundHandler.play();
         }

         boolean var4 = this.soundify$isAccepting(var1);
         if (var4 && !this.soundify$wasAccepting) {
            RejectSoundHandler.playAccept();
         }

         this.soundify$wasRejecting = var3;
         this.soundify$wasAccepting = var4;
      } else {
         this.soundify$wasRejecting = false;
         this.soundify$wasAccepting = false;
      }
   }

   @Inject(method = "method_7619", at = @At("RETURN"))
   private void soundify$playRejectWhenSlotRejects(int var1, int var2, class_1799 var3, CallbackInfo var4) {
      this.soundify$updateRejectState();
   }

   @Unique
   private boolean soundify$isAccepting(class_1703 var1) {
      return var1 instanceof class_1706 var2 ? RejectSoundHandler.isAnvilAccepted(var2) : false;
   }
}
