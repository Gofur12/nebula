package com.soundify.mixin.client.inventory;

import com.soundify.feature.inventory.CraftingSoundRegistry;
import com.soundify.util.GuiScreenAdapter;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1734;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_481;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_636.class)
public class CraftingResultPickupSoundMixin {
   private final ThreadLocal<class_1799> capturedResultStack = new ThreadLocal<>();

   @Inject(method = "method_2906(IIILnet/minecraft/class_1713;Lnet/minecraft/class_1657;)V", at = @At("RETURN"))
   private void playCraftingResultSound(int var1, int var2, int var3, class_1713 var4, class_1657 var5, CallbackInfo var6) {
      class_1703 var7 = this.soundify$getCurrentMenu(var1, var4);
      if (var7 != null && this.soundify$isCraftingResultSlot(var7, var2)) {
         class_1799 var8 = this.capturedResultStack.get();
         this.capturedResultStack.remove();
         if (var8 != null && !var8.method_7960()) {
            switch (var4) {
               case field_7790:
               case field_7793:
               case field_7794:
                  CraftingSoundRegistry.playCraftSound(var8);
            }
         }
      } else {
         this.capturedResultStack.remove();
      }
   }

   private boolean soundify$isCraftingResultSlot(class_1703 var1, int var2) {
      return var2 >= 0 && var2 < var1.field_7761.size() && var1.field_7761.get(var2) instanceof class_1734;
   }

   private class_1703 soundify$getCurrentMenu(int var1, class_1713 var2) {
      class_310 var3 = class_310.method_1551();
      if (var3.field_1724 == null || var2 == null) {
         return null;
      }

      if (GuiScreenAdapter.getScreen(var3.field_1705) instanceof class_481) {
         return null;
      }

      class_1703 var4 = var3.field_1724.field_7512;
      return var1 == var4.field_7763 ? var4 : null;
   }

   @Inject(method = "method_2906(IIILnet/minecraft/class_1713;Lnet/minecraft/class_1657;)V", at = @At("HEAD"))
   private void captureCraftingResult(int var1, int var2, int var3, class_1713 var4, class_1657 var5, CallbackInfo var6) {
      class_1703 var7 = this.soundify$getCurrentMenu(var1, var4);
      if (var7 != null && this.soundify$isCraftingResultSlot(var7, var2)) {
         this.capturedResultStack.set(((class_1735)var7.field_7761.get(var2)).method_7677().method_7972());
      } else {
         this.capturedResultStack.remove();
      }
   }
}
