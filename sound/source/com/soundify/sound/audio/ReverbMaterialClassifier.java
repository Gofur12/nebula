package com.soundify.sound.audio;

import com.soundify.config.ReverbSettings;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_3481;

final class ReverbMaterialClassifier {
   static ReverbSettings.MaterialGroup classify(class_2680 var0) {
      class_2498 var1 = var0.method_26231();
      if (var0.method_26164(class_3481.field_15481) || var0.method_26164(class_3481.field_15503) || var1 == class_2498.field_11543) {
         return ReverbSettings.MaterialGroup.SOFT;
      } else if (var0.method_26164(class_3481.field_15475) || var0.method_26164(class_3481.field_15471) || var1 == class_2498.field_11547) {
         return ReverbSettings.MaterialGroup.WOOD;
      } else if (var1 == class_2498.field_11533 || var1 == class_2498.field_11531 || var1 == class_2498.field_24119) {
         return ReverbSettings.MaterialGroup.METAL;
      } else if (var1 == class_2498.field_11537) {
         return ReverbSettings.MaterialGroup.GLASS;
      } else if (var1 == class_2498.field_11526
         || var1 == class_2498.field_11529
         || var1 == class_2498.field_11535
         || var1 == class_2498.field_37640
         || var1 == class_2498.field_11548) {
         return ReverbSettings.MaterialGroup.EARTH;
      } else {
         return var1 != class_2498.field_11544
               && var1 != class_2498.field_29033
               && var1 != class_2498.field_22146
               && var1 != class_2498.field_27202
               && var1 != class_2498.field_27203
            ? ReverbSettings.MaterialGroup.OTHER
            : ReverbSettings.MaterialGroup.STONE;
      }
   }

   private ReverbMaterialClassifier() {
   }
}
