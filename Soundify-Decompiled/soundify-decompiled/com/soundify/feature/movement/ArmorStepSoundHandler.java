package com.soundify.feature.movement;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_3414;

public final class ArmorStepSoundHandler {
   private static class_3414 cachedEquipSound;
   private static ArmorStepSoundHandler.ArmorStepSound cachedArmorStepSound;
   private static boolean armorSoundCacheResolved;
   private static final SoundPitch WALK_PITCH = new SoundPitch(0.8F, 1.0F);
   private static final SoundPitch SPRINT_PITCH = new SoundPitch(1.1F, 1.3F);
   private static final SoundPitch RUN_PITCH = new SoundPitch(0.9F, 1.1F);
   private static final float ARMOR_VOLUME = 0.85F;
   private static final float RUN_VOLUME = 0.45F;

   public static void playMovementStepSounds(class_1309 var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1724 != null && var1.field_1687 != null) {
         if (var0 instanceof class_1657 var2 && var2 == var1.field_1724) {
            if (ArmorEquipment.isWearingArmor(var2)) {
               playArmorStepSound(var2, var1);
            } else {
               playRunSound(var2, var1);
            }
         }
      }
   }

   private static void playArmorStepSound(class_1657 var0, class_310 var1) {
      ArmorStepSoundHandler.ArmorStepSound var2 = resolveArmorStepSound(var0);
      if (var2 != null && var2.sound() != null) {
         SoundPitch var3 = var0.method_5624() ? SPRINT_PITCH : WALK_PITCH;
         float var4 = var3.nextForSound(var2.configId(), var1.field_1687.method_8409());
         SoundPlayback.playOnPlayerConfigured(var0, var2.sound(), 0.85F, var4);
      }
   }

   private static void playRunSound(class_1657 var0, class_310 var1) {
      if (var0.method_5624()) {
         SoundPitch var2 = RUN_PITCH;
         float var3 = var2.nextForSound("armor_run", var1.field_1687.method_8409());
         SoundPlayback.playOnPlayerConfigured(var0, SoundTriggers.get("armor_run"), 0.45F, var3);
      }
   }

   private static ArmorStepSoundHandler.ArmorStepSound resolveArmorStepSound(class_1657 var0) {
      class_1799 var1 = ArmorEquipment.primaryArmor(var0);
      if (var1.method_7960()) {
         armorSoundCacheResolved = true;
         cachedEquipSound = null;
         cachedArmorStepSound = null;
         return null;
      }

      class_3414 var2 = ArmorEquipment.equipSound(var1);
      if (armorSoundCacheResolved && cachedEquipSound == var2) {
         return cachedArmorStepSound;
      }

      armorSoundCacheResolved = true;
      cachedEquipSound = var2;
      if (var2 != null && var2.comp_3319() != null) {
         String var3 = var2.comp_3319().method_12832();
         if (var3.contains("leather")) {
            return cachedArmorStepSound = new ArmorStepSoundHandler.ArmorStepSound(SoundTriggers.get("armor_leather"), "armor_leather");
         } else if (var3.contains("chain")) {
            return cachedArmorStepSound = new ArmorStepSoundHandler.ArmorStepSound(SoundTriggers.get("armor_chain"), "armor_chain");
         } else if (var3.contains("iron")) {
            return cachedArmorStepSound = new ArmorStepSoundHandler.ArmorStepSound(SoundTriggers.get("armor_iron"), "armor_iron");
         } else if (var3.contains("gold")) {
            return cachedArmorStepSound = new ArmorStepSoundHandler.ArmorStepSound(SoundTriggers.get("armor_gold"), "armor_gold");
         } else if (var3.contains("diamond")) {
            return cachedArmorStepSound = new ArmorStepSoundHandler.ArmorStepSound(SoundTriggers.get("armor_diamond"), "armor_diamond");
         } else if (var3.contains("copper")) {
            return cachedArmorStepSound = new ArmorStepSoundHandler.ArmorStepSound(SoundTriggers.get("armor_copper"), "armor_copper");
         } else {
            return var3.contains("netherite")
               ? (cachedArmorStepSound = new ArmorStepSoundHandler.ArmorStepSound(SoundTriggers.get("armor_netherite"), "armor_netherite"))
               : (cachedArmorStepSound = new ArmorStepSoundHandler.ArmorStepSound(var2, var2.comp_3319().toString()));
         }
      } else {
         cachedArmorStepSound = null;
         return null;
      }
   }

   private ArmorStepSoundHandler() {
   }

   record ArmorStepSound(class_3414 sound, String configId) {
   }
}
