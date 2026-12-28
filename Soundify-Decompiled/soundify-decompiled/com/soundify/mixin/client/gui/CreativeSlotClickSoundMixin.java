package com.soundify.mixin.client.gui;

import com.soundify.feature.inventory.InventoryInteractionSounds;
import com.soundify.feature.inventory.InventorySoundHandler;
import com.soundify.feature.inventory.QuickCraftSoundFeedback;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1761;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_481;
import net.minecraft.class_1761.class_7916;
import net.minecraft.class_481.class_483;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_481.class)
public abstract class CreativeSlotClickSoundMixin {
   @Unique
   private boolean soundify$capturedPaletteSlot;
   @Unique
   private InventoryInteractionSounds.Snapshot soundify$beforeClick;
   @Unique
   private class_1799 soundify$capturedCursorStack;
   @Unique
   private class_1799 soundify$capturedSlotStack = class_1799.field_8037;
   @Shadow
   private class_1735 field_2889;
   @Shadow
   private static class_1761 field_2896;

   @Invoker("method_2470")
   protected abstract boolean soundify$isCreativeSlot(class_1735 var1);

   @Unique
   private boolean soundify$cursorStackWasPlaced(class_1799 var1) {
      return this.soundify$cursorStackWasRemoved(var1);
   }

   @Inject(method = "method_2383(Lnet/minecraft/class_1735;IILnet/minecraft/class_1713;)V", at = @At("RETURN"))
   private void soundify$playSlotClickSound(class_1735 var1, int var2, int var3, class_1713 var4, CallbackInfo var5) {
      if (var4 == null) {
         this.soundify$clearCapturedClickState();
      } else {
         class_481 var6 = (class_481)this;
         class_1799 var7 = ((class_483)var6.method_17577()).method_34255();
         class_1799 var8 = var1 != null ? var1.method_7677() : class_1799.field_8037;
         boolean var9 = !class_1799.method_7973(this.soundify$capturedCursorStack, var7);
         boolean var10 = !class_1799.method_7973(this.soundify$capturedSlotStack, var8);
         InventorySoundHandler var11 = InventorySoundHandler.getInstance();
         if (var4 != class_1713.field_7789 && this.soundify$playCursorDropSound(var11, var1, var2, var7, var9)) {
            this.soundify$clearCapturedClickState();
         } else if (this.soundify$playPaletteSlotSound(var11, var4, var3, var7, var9)) {
            this.soundify$clearCapturedClickState();
         } else if (this.soundify$beforeClick != null && class_310.method_1551().field_1724 != null) {
            InventoryInteractionSounds.Snapshot var12 = InventoryInteractionSounds.capture(
               var6.method_17577(), class_310.method_1551().field_1724.field_7498, var1, var2, class_310.method_1551().field_1724.method_31548()
            );
            var11.playInteraction(
               InventoryInteractionSounds.classify(
                  var4, var3, this.soundify$beforeClick, var12, var6 instanceof QuickCraftSoundFeedback var13 && var13.soundify$hasDragPreview()
               )
            );
            this.soundify$clearCapturedClickState();
         } else {
            switch (var4) {
               case field_7790:
                  if (var1 != null) {
                     if (this.soundify$capturedCursorStack.method_7960() || !var10 && !var9) {
                        if (this.soundify$capturedCursorStack.method_7960() && var9 && !var7.method_7960()) {
                           var11.playHoldSound();
                        }
                     } else {
                        var11.playDropSound();
                     }
                  } else if (!this.soundify$capturedCursorStack.method_7960() && var9 && var2 == -999) {
                     var11.playDropItemSound();
                  } else if (!this.soundify$capturedCursorStack.method_7960() && var9) {
                     var11.playDropSound();
                  }
                  break;
               case field_7794:
               case field_7791:
                  if (var10) {
                     var11.playSwapSound();
                  }
                  break;
               case field_7796:
                  if (var9) {
                     var11.playHoldSound();
                  }
                  break;
               case field_7789:
                  if (var3 == 2 || var3 == 6 || var3 == 10) {
                     var11.playDropSound();
                  }
                  break;
               case field_7795:
                  if (!this.soundify$capturedSlotStack.method_7960() && var10) {
                     var11.playDropItemSound();
                  }
            }

            this.soundify$clearCapturedClickState();
         }
      }
   }

   @Unique
   private boolean soundify$shouldSuppressDropItemDuringSlotPlacement(class_1735 var1, class_1713 var2) {
      return var1 != null
         && var1 != this.field_2889
         && !this.soundify$capturedCursorStack.method_7960()
         && (var2 == class_1713.field_7790 || var2 == class_1713.field_7793 || var2 == class_1713.field_7789);
   }

   @Unique
   private boolean soundify$playCursorDropSound(InventorySoundHandler var1, class_1735 var2, int var3, class_1799 var4, boolean var5) {
      boolean var6 = var2 == null && var3 == -999;
      boolean var7 = var2 != null && var2 == this.field_2889;
      if (!var6 && !var7) {
         return false;
      } else if (!this.soundify$capturedCursorStack.method_7960() && var5 && this.soundify$cursorStackWasRemoved(var4)) {
         var1.playDropItemSound();
         return true;
      } else {
         return false;
      }
   }

   @Unique
   private boolean soundify$isPaletteSlot(class_1735 var1) {
      return var1 != null && field_2896 != null && field_2896.method_47312() != class_7916.field_41053 && this.soundify$isCreativeSlot(var1);
   }

   public CreativeSlotClickSoundMixin() {
      this.soundify$capturedCursorStack = class_1799.field_8037;
      this.soundify$capturedPaletteSlot = false;
   }

   @Unique
   private void soundify$clearCapturedClickState() {
      this.soundify$beforeClick = null;
      this.soundify$capturedSlotStack = class_1799.field_8037;
      this.soundify$capturedCursorStack = class_1799.field_8037;
      this.soundify$capturedPaletteSlot = false;
   }

   @Inject(method = "method_2383(Lnet/minecraft/class_1735;IILnet/minecraft/class_1713;)V", at = @At("HEAD"))
   private void soundify$captureClickState(class_1735 var1, int var2, int var3, class_1713 var4, CallbackInfo var5) {
      if (var4 == null) {
         this.soundify$clearCapturedClickState();
      } else {
         class_481 var6 = (class_481)this;
         this.soundify$capturedCursorStack = ((class_483)var6.method_17577()).method_34255().method_7972();
         this.soundify$capturedSlotStack = var1 != null && var1.method_7681() ? var1.method_7677().method_7972() : class_1799.field_8037;
         this.soundify$capturedPaletteSlot = this.soundify$isPaletteSlot(var1);
         this.soundify$beforeClick = !this.soundify$capturedPaletteSlot
               && (var1 == null || var1 != this.field_2889)
               && class_310.method_1551().field_1724 != null
            ? InventoryInteractionSounds.capture(
               var6.method_17577(), class_310.method_1551().field_1724.field_7498, var1, var2, class_310.method_1551().field_1724.method_31548()
            )
            : null;
         if (this.soundify$shouldSuppressDropItemDuringSlotPlacement(var1, var4)) {
            InventorySoundHandler.getInstance().suppressDropItemSoundOnce();
         }
      }
   }

   @Unique
   private boolean soundify$cursorStackWasRemoved(class_1799 var1) {
      if (var1.method_7960()) {
         return true;
      } else {
         return !class_1799.method_31577(this.soundify$capturedCursorStack, var1) ? true : var1.method_7947() < this.soundify$capturedCursorStack.method_7947();
      }
   }

   @Unique
   private boolean soundify$playPaletteSlotSound(InventorySoundHandler var1, class_1713 var2, int var3, class_1799 var4, boolean var5) {
      if (!this.soundify$capturedPaletteSlot) {
         return false;
      }

      switch (var2) {
         case field_7790:
         case field_7794:
         case field_7793:
            if (!this.soundify$capturedCursorStack.method_7960() && var5) {
               if (this.soundify$cursorStackWasPlaced(var4)) {
                  var1.playDropSound();
               } else {
                  var1.playHoldSound();
               }
            } else if (this.soundify$capturedCursorStack.method_7960() && var5 && !var4.method_7960()) {
               var1.playHoldSound();
            }

            return true;
         case field_7791:
            if (!this.soundify$capturedSlotStack.method_7960() && var3 >= 0) {
               var1.playSwapSound();
            }

            return true;
         case field_7796:
            if (var5 && !var4.method_7960()) {
               var1.playHoldSound();
            }

            return true;
         case field_7789:
            if (var3 == 2 || var3 == 6 || var3 == 10) {
               var1.playDropSound();
            }

            return true;
         case field_7795:
            if (!this.soundify$capturedSlotStack.method_7960()) {
               var1.playDropItemSound();
            }

            return true;
         default:
            return true;
      }
   }
}
