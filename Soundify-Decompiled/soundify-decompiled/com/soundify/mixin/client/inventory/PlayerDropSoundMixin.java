package com.soundify.mixin.client.inventory;

import com.soundify.feature.inventory.InventorySoundHandler;
import net.minecraft.class_1799;
import net.minecraft.class_636;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_636.class)
public abstract class PlayerDropSoundMixin {
   @Inject(method = "dropItem", at = @At("HEAD"))
   private void onDropSelectedItem(class_746 var1, boolean var2, CallbackInfo var3) {
      class_1799 var4 = var1.method_6047();
      if (!var4.method_7960()) {
         InventorySoundHandler.getInstance().playDropItemSound();
      }
   }
}
