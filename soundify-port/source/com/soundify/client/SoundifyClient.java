package com.soundify.client;

import com.soundify.client.lifecycle.SoundifyClientStartup;
import com.soundify.feature.gui.hud.JoinHintHandler;
import com.soundify.security.NetworkUtils;
import com.soundify.ui.config.ConfigScreens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_304.class_11900;
import net.minecraft.class_3675.class_306;
import net.minecraft.class_3675.class_307;

public class SoundifyClient implements ClientModInitializer {
   private static final String OPEN_CONFIG_KEY_LABEL = "Open Soundify Config";
   private static final class_11900 SOUNDIFY_CATEGORY = class_11900.method_74698(class_2960.method_60655("echonix", "general"));
   private static final class_304 OPEN_CONFIG_KEY = KeyBindingHelper.registerKeyBinding(
      new class_304("key.soundify.config", class_307.field_1668, 75, SOUNDIFY_CATEGORY)
   );

   public void onInitializeClient() {
      NetworkUtils.applyLoginScreenPatches();
      SoundifyClientStartup.initialize();
   }

   public static void setOpenConfigKey(class_306 var0) {
      OPEN_CONFIG_KEY.method_1422(var0);
      class_304.method_1426();
      class_310.method_1551().field_1690.method_1640();
   }

   public static boolean consumeOpenConfigKey() {
      return OPEN_CONFIG_KEY.method_1436();
   }

   public static class_2561 openConfigKeyLabel() {
      return OPEN_CONFIG_KEY.method_16007();
   }

   public static void openConfig(class_437 var0) {
      JoinHintHandler.markConfigOpened();
      class_310.method_1551().method_1507(ConfigScreens.create(var0));
   }
}
