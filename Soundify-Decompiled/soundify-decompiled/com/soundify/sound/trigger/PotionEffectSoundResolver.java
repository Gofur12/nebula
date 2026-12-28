package com.soundify.sound.trigger;

import java.util.List;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_3414;
import net.minecraft.class_6880;

public final class PotionEffectSoundResolver {
   private static final int TICKS_PER_SECOND = 20;
   private static final List<PotionEffectSoundResolver.EffectSoundRule> EFFECT_SOUNDS = List.of(
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5899, "poison"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5903, "hunger"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5920, "player_died"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5904, "speed"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5913, "leaping"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5906, "slow_falling"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5911, "weakness"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5909, "slowness"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5901, "mining_fatigue"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5905, "invisibility"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5898, "absorption"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5924, "regen"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5907, "resistance"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5910, "strength"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5918, "fire_resistance"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5925, "nightvision"),
      new PotionEffectSoundResolver.EffectSoundRule(class_1294.field_5923, "water_breathing")
   );

   private PotionEffectSoundResolver() {
   }

   private static boolean hasDecimalSecondDuration(class_1293 var0) {
      int var1 = var0.method_5584();
      return var1 > 0 && var1 % 20 != 0;
   }

   public static class_3414 resolve(class_1293 var0) {
      return hasDecimalSecondDuration(var0) && !var0.method_5579().method_55838(class_1294.field_5899) ? null : resolve(var0.method_5579());
   }

   public static class_3414 resolve(class_6880<class_1291> var0) {
      for (PotionEffectSoundResolver.EffectSoundRule var2 : EFFECT_SOUNDS) {
         if (var0.method_55838(var2.effect())) {
            return SoundTriggers.get(var2.soundId());
         }
      }

      return null;
   }

   private record EffectSoundRule(class_6880<class_1291> effect, String soundId) {
   }
}
