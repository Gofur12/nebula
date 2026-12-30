package com.soundify.sound.replacement;

import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.class_1110;
import net.minecraft.class_2960;
import net.minecraft.class_3298;

public final class ReplacementEventRegistry {
   public static boolean resourceGateOpen() {
      return CustomSoundReplacements.resourceGateOpen();
   }

   public static void initialize() {
      CustomSoundReplacements.initialize();
   }

   private ReplacementEventRegistry() {
   }

   public static void applyTo(Map<class_2960, class_3298> var0, BiConsumer<class_2960, class_1110> var1) {
      CustomSoundReplacements.applyTo(var0, var1);
   }
}
