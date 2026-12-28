package com.soundify.feature.block;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2680;

public final class MetalBlockBreakSoundTargets {
   private static final Set<class_2248> TARGET_BLOCKS = createTargetBlocks();

   private MetalBlockBreakSoundTargets() {
   }

   private static Set<class_2248> createTargetBlocks() {
      HashSet var0 = new HashSet<>(
         Set.of(
            class_2246.field_10381,
            class_2246.field_10085,
            class_2246.field_10205,
            class_2246.field_10002,
            class_2246.field_10441,
            class_2246.field_10234,
            class_2246.field_10201,
            class_2246.field_22109,
            class_2246.field_10418,
            class_2246.field_29219,
            class_2246.field_10212,
            class_2246.field_29027,
            class_2246.field_10571,
            class_2246.field_29026,
            class_2246.field_10080,
            class_2246.field_29030,
            class_2246.field_27120,
            class_2246.field_29221,
            class_2246.field_10090,
            class_2246.field_29028,
            class_2246.field_10013,
            class_2246.field_29220,
            class_2246.field_10442,
            class_2246.field_29029,
            class_2246.field_23077,
            class_2246.field_10213,
            class_2246.field_33509
         )
      );
      Collections.addAll(
         var0,
         class_2246.field_27119,
         class_2246.field_27118,
         class_2246.field_27117,
         class_2246.field_27116,
         class_2246.field_27124,
         class_2246.field_27123,
         class_2246.field_27122,
         class_2246.field_27121,
         class_2246.field_27133,
         class_2246.field_27135,
         class_2246.field_27134,
         class_2246.field_33407,
         class_2246.field_27138,
         class_2246.field_27137,
         class_2246.field_27136,
         class_2246.field_33408
      );
      return Collections.unmodifiableSet(var0);
   }

   public static boolean isTargetBlock(class_2680 var0) {
      return var0 != null && !var0.method_26215() && TARGET_BLOCKS.contains(var0.method_26204());
   }
}
