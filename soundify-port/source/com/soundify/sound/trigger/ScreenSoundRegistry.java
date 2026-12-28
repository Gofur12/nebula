package com.soundify.sound.trigger;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_3414;
import net.minecraft.class_3917;

public class ScreenSoundRegistry {
   private static final Map<class_3917<?>, ScreenSoundData> SCREEN_SOUNDS = new HashMap<>();

   public static ScreenSoundData getSoundDataForScreen(class_3917<?> var0) {
      return SCREEN_SOUNDS.get(var0);
   }

   private static void register(class_3917<?> var0, ScreenSoundData var1) {
      SCREEN_SOUNDS.put(var0, var1);
   }

   public static boolean hasCustomSound(class_3917<?> var0) {
      return SCREEN_SOUNDS.containsKey(var0);
   }

   static {
      register(class_3917.field_17329, new ScreenSoundData(SoundTriggers.get("anvil_open")));
      register(class_3917.field_17330, new ScreenSoundData(SoundTriggers.get("beacon_open")));
      register(class_3917.field_17332, new ScreenSoundData(SoundTriggers.get("brewing_stand_open")));
      register(class_3917.field_17343, new ScreenSoundData(SoundTriggers.get("cartography_table_open")));
      register(class_3917.field_17333, new ScreenSoundData(SoundTriggers.get("crafting_table_open")));
      register(class_3917.field_46790, new ScreenSoundData(SoundTriggers.get("crafter_open")));
      register(class_3917.field_17334, new ScreenSoundData(SoundTriggers.get("enchanting_table_open")));
      register(class_3917.field_17335, new ScreenSoundData(SoundTriggers.get("furnace_open")));
      register(class_3917.field_17331, new ScreenSoundData(SoundTriggers.get("blast_furnace_open")));
      register(class_3917.field_17336, new ScreenSoundData(SoundTriggers.get("grindstone_open")));
      register(class_3917.field_17338, new ScreenSoundData(SoundTriggers.get("lectern_open")));
      register(class_3917.field_17339, new ScreenSoundData(SoundTriggers.get("loom_open")));
      register(class_3917.field_17328, new ScreenSoundData(SoundTriggers.get("container_open")));
      register(class_3917.field_17337, new ScreenSoundData(SoundTriggers.get("hopper_open")));
      register(class_3917.field_22484, new ScreenSoundData(SoundTriggers.get("smithing_table_open")));
      register(class_3917.field_17342, new ScreenSoundData(SoundTriggers.get("smoker_open")));
      register(class_3917.field_17625, new ScreenSoundData(SoundTriggers.get("stonecutter_open")));
   }

   public static class_3414 getSoundForScreen(class_3917<?> var0) {
      ScreenSoundData var1 = SCREEN_SOUNDS.get(var0);
      return var1 != null ? var1.getSound() : null;
   }
}
