package com.soundify.mixin.client.inventory;

import com.soundify.feature.inventory.InventoryInteractionSounds;
import com.soundify.feature.inventory.InventorySoundHandler;
import com.soundify.feature.inventory.QuickCraftSoundFeedback;
import com.soundify.util.GuiScreenAdapter;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_310;
import net.minecraft.class_481;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_636.class)
public class InventorySlotClickSoundMixin {
   @Unique
   private InventoryInteractionSounds.Snapshot soundify$beforeClick;

   @Inject(method = "method_2906(IIILnet/minecraft/class_1713;Lnet/minecraft/class_1657;)V", at = @At("HEAD"))
   private void onClickSlotHead(int var1, int var2, int var3, class_1713 var4, class_1657 var5, CallbackInfo var6) {
      this.soundify$beforeClick = null;
      class_1703 var7 = this.soundify$currentMenu(var1, var4);
      if (var7 != null) {
         this.soundify$beforeClick = InventoryInteractionSounds.capture(var7, var7, this.soundify$slot(var7, var2), var2, var5.method_31548());
      }
   }

   @Unique
   private class_1703 soundify$currentMenu(int var1, class_1713 var2) {
      class_310 var3 = class_310.method_1551();
      if (var3.field_1724 != null && var2 != null && !(GuiScreenAdapter.getScreen(var3.field_1705) instanceof class_481)) {
         class_1703 var4 = var3.field_1724.field_7512;
         return var4.field_7763 == var1 ? var4 : null;
      } else {
         return null;
      }
   }

   @Unique
   private class_1735 soundify$slot(class_1703 var1, int var2) {
      return var2 >= 0 && var2 < var1.field_7761.size() ? (class_1735)var1.field_7761.get(var2) : null;
   }

   @Inject(method = "method_2906(IIILnet/minecraft/class_1713;Lnet/minecraft/class_1657;)V", at = @At("RETURN"))
   private void onClickSlotReturn(int var1, int var2, int var3, class_1713 var4, class_1657 var5, CallbackInfo var6) {
      InventoryInteractionSounds.Snapshot var7 = this.soundify$beforeClick;
      this.soundify$beforeClick = null;
      class_1703 var8 = this.soundify$currentMenu(var1, var4);
      if (var7 != null && var8 != null && var7.menu() == var8) {
         InventoryInteractionSounds.Snapshot var9 = InventoryInteractionSounds.capture(var8, var8, this.soundify$slot(var8, var2), var2, var5.method_31548());
         InventorySoundHandler.getInstance()
            .playInteraction(
               InventoryInteractionSounds.classify(
                  var4,
                  var3,
                  var7,
                  var9,
                  GuiScreenAdapter.getScreen(class_310.method_1551().field_1705) instanceof QuickCraftSoundFeedback var10 && var10.soundify$hasDragPreview()
               )
            );
      }
   }
}
