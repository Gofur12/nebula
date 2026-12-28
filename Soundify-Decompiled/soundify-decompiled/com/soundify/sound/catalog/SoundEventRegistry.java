package com.soundify.sound.catalog;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import net.minecraft.class_6880;
import net.minecraft.class_7923;

public final class SoundEventRegistry {
   public static final String MOD_ID = "soundify-reborn";
   private static final Map<String, class_3414> MOD_EVENTS = new LinkedHashMap<>();

   public static class_3414 vanilla(class_6880<class_3414> var0) {
      return (class_3414)var0.comp_349();
   }

   public static class_3414 register(String var0) {
      class_2960 var1 = id(var0);
      class_3414 var2 = (class_3414)class_7923.field_41172.method_63535(var1);
      if (var2 != null) {
         MOD_EVENTS.put(var0, var2);
         return var2;
      } else {
         class_3414 var3 = class_3414.method_47908(var1);
         class_3414 var4 = (class_3414)class_2378.method_10230(class_7923.field_41172, var1, var3);
         MOD_EVENTS.put(var0, var4);
         return var4;
      }
   }

   private SoundEventRegistry() {
   }

   public static class_2960 id(String var0) {
      return class_2960.method_60655("soundify-reborn", var0);
   }

   public static Collection<String> ids() {
      return Collections.unmodifiableSet(MOD_EVENTS.keySet());
   }

   public static class_3414 get(String var0) {
      return MOD_EVENTS.get(var0);
   }
}
