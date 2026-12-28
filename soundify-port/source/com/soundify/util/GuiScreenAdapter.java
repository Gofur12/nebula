package com.soundify.util;

import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_374;
import net.minecraft.class_4071;
import net.minecraft.class_437;

public class GuiScreenAdapter {
   public static class_437 getScreen(class_329 var0) {
      return class_310.method_1551().field_1755;
   }

   public static void setScreen(class_329 var0, class_437 var1) {
      class_310.method_1551().method_1507(var1);
   }

   public static class_4071 getOverlay(class_329 var0) {
      return class_310.method_1551().method_18506();
   }

   public static class_374 getToastManager(class_329 var0) {
      return class_310.method_1551().method_1566();
   }
}
