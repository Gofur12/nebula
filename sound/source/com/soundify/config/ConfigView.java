package com.soundify.config;

import com.soundify.ui.config.ConfigScreens;
import net.minecraft.class_437;

@Deprecated(forRemoval = false)
public final class ConfigView {
   private ConfigView() {
   }

   public static boolean isConfigScreen(class_437 var0) {
      return ConfigScreens.isConfigScreen(var0);
   }

   public static class_437 create(class_437 var0) {
      return ConfigScreens.create(var0);
   }
}
