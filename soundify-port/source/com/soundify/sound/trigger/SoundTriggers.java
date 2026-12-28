package com.soundify.sound.trigger;

import com.soundify.sound.catalog.CustomSounds;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import net.minecraft.class_7923;

public final class SoundTriggers {
   private static final Map<String, String> TRIGGER_SOUND_IDS = createTriggerSoundIds();

   private static Map<String, String> createTriggerSoundIds() {
      LinkedHashMap var0 = new LinkedHashMap();
      var0.put("death_screen_respawn", "revive");
      var0.put("armor_run", "run");
      var0.put("keyboard_type", "type");
      var0.put("keyboard_backspace", "backtype");
      var0.put("inventory_pickup", "drop_item");
      var0.put("inventory_place", "place_inventory_slot");
      var0.put("inventory_hold", "hold_item");
      var0.put("inventory_swap", "swap_slot");
      return Collections.unmodifiableMap(var0);
   }

   public static class_3414 byId(String var0) {
      String var1 = soundId(var0);
      return CustomSounds.byId(var1);
   }

   public static class_3414 get(String var0) {
      String var1 = soundId(var0);
      return CustomSounds.get(var1);
   }

   public static class_3414 resolve(String var0) {
      if (var0 != null && !var0.isBlank()) {
         class_3414 var1 = byId(var0);
         if (var1 != null) {
            return var1;
         }

         class_2960 var2 = class_2960.method_12829(soundId(var0));
         if (var2 == null) {
            return null;
         }

         class_3414 var3 = (class_3414)class_7923.field_41172.method_63535(var2);
         return var3 == null ? class_3414.method_47908(var2) : var3;
      } else {
         return null;
      }
   }

   private SoundTriggers() {
   }

   public static Map<String, String> triggerSoundIds() {
      return TRIGGER_SOUND_IDS;
   }

   public static String soundId(String var0) {
      return TRIGGER_SOUND_IDS.getOrDefault(var0, var0);
   }
}
