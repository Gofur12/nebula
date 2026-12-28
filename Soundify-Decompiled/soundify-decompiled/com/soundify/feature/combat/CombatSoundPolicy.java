package com.soundify.feature.combat;

import net.minecraft.class_1309;

final class CombatSoundPolicy {
   private static final float MIN_DAMAGE = 0.01F;

   static boolean isDead(class_1309 var0) {
      return var0 == null || var0.method_6032() <= 0.0F || !var0.method_5805() || var0.method_31481();
   }

   static boolean hasMeaningfulDamage(float var0) {
      return var0 > 0.01F;
   }

   private CombatSoundPolicy() {
   }

   static boolean expired(long var0, long var2, long var4) {
      return var0 - var2 > var4;
   }
}
