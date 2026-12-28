package com.soundify.feature.movement;

import net.minecraft.class_10192;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_3414;
import net.minecraft.class_6880;
import net.minecraft.class_9334;

public final class ArmorEquipment {
   public static class_3414 equipSound(class_1799 var0) {
      class_10192 var1 = equippable(var0);
      if (var1 == null) {
         return null;
      }

      class_6880 var2 = var1.comp_3175();
      return var2 != null ? (class_3414)var2.comp_349() : null;
   }

   private static class_10192 equippable(class_1799 var0) {
      return var0 != null && !var0.method_7960() ? (class_10192)var0.method_58694(class_9334.field_54196) : null;
   }

   public static boolean isWearingBoots(class_1657 var0) {
      class_1799 var1 = boots(var0);
      if (var1.method_7960()) {
         return false;
      }

      class_10192 var2 = equippable(var1);
      return var2 != null && var2.comp_3174() == class_1304.field_6166;
   }

   public static boolean isWearingArmor(class_1657 var0) {
      for (class_1304 var4 : new class_1304[]{class_1304.field_6166, class_1304.field_6172, class_1304.field_6174, class_1304.field_6169}) {
         class_1799 var5 = var0.method_6118(var4);
         if (!var5.method_7960() && equippable(var5) != null) {
            return true;
         }
      }

      return false;
   }

   public static class_1799 primaryArmor(class_1657 var0) {
      for (class_1304 var4 : new class_1304[]{class_1304.field_6166, class_1304.field_6172, class_1304.field_6174, class_1304.field_6169}) {
         class_1799 var5 = var0.method_6118(var4);
         if (!var5.method_7960() && equippable(var5) != null) {
            return var5;
         }
      }

      return class_1799.field_8037;
   }

   public static class_1799 boots(class_1657 var0) {
      return var0.method_6118(class_1304.field_6166);
   }

   private ArmorEquipment() {
   }
}
