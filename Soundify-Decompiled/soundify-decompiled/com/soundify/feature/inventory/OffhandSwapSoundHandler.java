package com.soundify.feature.inventory;

import com.soundify.util.GuiScreenAdapter;
import net.minecraft.class_310;

public final class OffhandSwapSoundHandler {
   private static boolean keyWasDown;

   private OffhandSwapSoundHandler() {
   }

   public static void onClientTick(class_310 var0) {
      boolean var1 = var0.field_1690.field_1831.method_1434();
      if (var1
         && !keyWasDown
         && var0.field_1724 != null
         && var0.field_1687 != null
         && GuiScreenAdapter.getScreen(var0.field_1705) == null
         && (!var0.field_1724.method_6047().method_7960() || !var0.field_1724.method_6079().method_7960())) {
         InventorySoundHandler.getInstance().playOffhandSwapSound();
      }

      keyWasDown = var1;
   }
}
