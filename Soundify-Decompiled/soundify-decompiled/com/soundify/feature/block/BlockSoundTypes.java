package com.soundify.feature.block;

import com.soundify.sound.trigger.SoundTriggers;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3481;

public final class BlockSoundTypes {
   private static final class_2498 OAK_LOG = log("oak_log");
   private static final class_2498 SPRUCE_LOG = log("spruce_log");
   private static final class_2498 ACACIA_LOG = soundType("acacia_log_break", "acacia_log_step", "acacia_log_break", "acacia_log_dig", class_3417.field_14607);
   private static final class_2498 BOOKSHELF = soundType(
      class_3417.field_40967, SoundTriggers.get("bookshelf_step"), SoundTriggers.get("bookshelf_place"), class_3417.field_14808, class_3417.field_14607
   );
   private static final class_2498 CHISELED_BOOKSHELF = soundType(
      class_3417.field_40967, SoundTriggers.get("bookshelf_step"), SoundTriggers.get("bookshelf_place"), class_3417.field_40969, class_3417.field_40968
   );
   private static final class_2498 CHEST = soundType(
      class_3417.field_15215, SoundTriggers.get("chest_step"), SoundTriggers.get("chest_place"), class_3417.field_14808, class_3417.field_14607
   );
   private static final class_2498 CLAY = soundType(
      class_3417.field_15211, SoundTriggers.get("clay_step"), class_3417.field_14609, class_3417.field_14697, class_3417.field_15156
   );
   private static final class_2498 TORCH = withChiseledBookshelfBreak(class_2498.field_11547);
   private static final class_2498 LADDER = withChiseledBookshelfBreak(class_2498.field_11532);
   private static final class_2498 WOOD_BUTTON = withChiseledBookshelfBreak(class_2498.field_11547);
   private static final class_2498 BAMBOO_BUTTON = withChiseledBookshelfBreak(class_2498.field_40314);
   private static final class_2498 NETHER_WOOD_BUTTON = withChiseledBookshelfBreak(class_2498.field_40315);
   private static final class_2498 TRIPWIRE_HOOK = withChiseledBookshelfBreak(class_2498.field_11547);
   private static final class_2498 HAY_BLOCK = soundType("hay_block_break", "hay_block_step", "hay_block_place", "hay_block_break", class_3417.field_14965);
   private static final class_2498 ICE = soundType("ice_break", "ice_step", "ice_place", "ice_break", class_3417.field_14666);
   private static final class_2498 PACKED_ICE = soundType("packed_ice_break", "packed_ice_step", "packed_ice_place", "packed_ice_break", class_3417.field_14666);
   private static final class_2498 MUD = withStep(class_2498.field_37640, "mud_step");
   private static final class_2498 MUDDY_MANGROVE_ROOTS = withStep(class_2498.field_37639, "mud_step");
   private static final class_2498 CONCRETE = withStep(class_2498.field_11544, "concrete_walk");
   private static final class_2498 MOSS = withStep(class_2498.field_28697, "moss_step");
   private static final class_2498 MOSS_CARPET = withStep(class_2498.field_28696, "moss_step");
   private static final class_2498 LEAVES = withStep(class_2498.field_11535, "leaves_through");
   private static final class_2498 CHERRY_LEAVES = withStep(class_2498.field_42768, "leaves_through");
   private static final class_2498 AZALEA_LEAVES = withStep(class_2498.field_28702, "leaves_through");
   private static final Map<class_2248, class_2498> SOUND_TYPES = createSoundTypes();

   public static class_2498 forState(class_2680 var0) {
      return SOUND_TYPES.get(var0.method_26204());
   }

   public static class_3414 stepSound(class_3414 var0, boolean var1) {
      return var1 && var0.comp_3319().equals(CONCRETE.method_10594().comp_3319()) ? SoundTriggers.get("concrete_run") : var0;
   }

   public static class_3414 customFallSound(class_2680 var0) {
      if (var0.method_26164(class_3481.field_15503)) {
         return SoundTriggers.get("leaves_fall");
      }

      class_2498 var1 = forState(var0);
      if (var1 == null) {
         var1 = var0.method_26231();
      }

      class_3414 var2 = var1.method_10593();
      if (var2 == class_3417.field_14607) {
         return SoundTriggers.get("wood_fall");
      } else if (var2 == class_3417.field_14723) {
         return SoundTriggers.get("stone_fall");
      } else if (var2 == class_3417.field_14943) {
         return SoundTriggers.get("sand_fall");
      } else {
         return var2 == class_3417.field_14965 ? SoundTriggers.get("dirt_fall") : null;
      }
   }

   public static void initialize() {
   }

   private static class_2498 withStep(class_2498 var0, String var1) {
      return new class_2498(
         var0.method_10597(), var0.method_10599(), var0.method_10595(), SoundTriggers.get(var1), var0.method_10598(), var0.method_10596(), var0.method_10593()
      );
   }

   private static class_2498 withChiseledBookshelfBreak(class_2498 var0) {
      return new class_2498(
         var0.method_10597(), var0.method_10599(), class_3417.field_40967, var0.method_10594(), var0.method_10598(), var0.method_10596(), var0.method_10593()
      );
   }

   private static class_2498 soundType(class_3414 var0, class_3414 var1, class_3414 var2, class_3414 var3, class_3414 var4) {
      return new class_2498(1.0F, 1.0F, var0, var1, var2, var3, var4);
   }

   private static class_2498 soundType(String var0, String var1, String var2, String var3, class_3414 var4) {
      return soundType(SoundTriggers.get(var0), SoundTriggers.get(var1), SoundTriggers.get(var2), SoundTriggers.get(var3), var4);
   }

   private static class_2498 soundType(String var0, String var1, String var2, String var3, String var4) {
      return soundType(SoundTriggers.get(var0), SoundTriggers.get(var1), SoundTriggers.get(var2), SoundTriggers.get(var3), SoundTriggers.get(var4));
   }

   private static class_2498 log(String var0) {
      return soundType(var0 + "_break", var0 + "_step", var0 + "_break", var0 + "_break", class_3417.field_14607);
   }

   private static void register(Map<class_2248, class_2498> var0, class_2498 var1, class_2248... var2) {
      for (class_2248 var6 : var2) {
         var0.put(var6, var1);
      }
   }

   private static void register(Map<class_2248, class_2498> var0, class_2498 var1, Iterable<class_2248> var2) {
      for (class_2248 var4 : var2) {
         var0.put(var4, var1);
      }
   }

   private static Map<class_2248, class_2498> createSoundTypes() {
      IdentityHashMap var0 = new IdentityHashMap();
      register(var0, OAK_LOG, class_2246.field_10431, class_2246.field_10519, class_2246.field_10126, class_2246.field_10250);
      register(var0, SPRUCE_LOG, class_2246.field_10037, class_2246.field_10436, class_2246.field_10155, class_2246.field_10558);
      register(var0, ACACIA_LOG, class_2246.field_10533, class_2246.field_10622, class_2246.field_9999, class_2246.field_10103);
      register(
         var0,
         SPRUCE_LOG,
         class_2246.field_10511,
         class_2246.field_10366,
         class_2246.field_10307,
         class_2246.field_10204,
         class_2246.field_10306,
         class_2246.field_10254,
         class_2246.field_10303,
         class_2246.field_10084,
         class_2246.field_10010,
         class_2246.field_10244,
         class_2246.field_10178,
         class_2246.field_10374,
         class_2246.field_54715,
         class_2246.field_54716,
         class_2246.field_54734,
         class_2246.field_54713,
         class_2246.field_37545,
         class_2246.field_37548,
         class_2246.field_37549,
         class_2246.field_37550
      );
      register(var0, BOOKSHELF, class_2246.field_10504);
      register(var0, CHISELED_BOOKSHELF, class_2246.field_40276);
      register(var0, CHEST, class_2246.field_10034, class_2246.field_10380);
      register(var0, CLAY, class_2246.field_10460);
      register(
         var0,
         TORCH,
         class_2246.field_10336,
         class_2246.field_10099,
         class_2246.field_10523,
         class_2246.field_10301,
         class_2246.field_22092,
         class_2246.field_22093,
         class_2246.field_61902,
         class_2246.field_61903
      );
      register(var0, LADDER, class_2246.field_9983);
      register(
         var0,
         WOOD_BUTTON,
         class_2246.field_10057,
         class_2246.field_10066,
         class_2246.field_10417,
         class_2246.field_10553,
         class_2246.field_10278,
         class_2246.field_42743,
         class_2246.field_10493,
         class_2246.field_54724,
         class_2246.field_37559
      );
      register(var0, BAMBOO_BUTTON, class_2246.field_40286);
      register(var0, NETHER_WOOD_BUTTON, class_2246.field_22100, class_2246.field_22101);
      register(var0, TRIPWIRE_HOOK, class_2246.field_10348);
      register(var0, HAY_BLOCK, class_2246.field_10359);
      register(var0, ICE, class_2246.field_10295, class_2246.field_10384);
      register(var0, PACKED_ICE, class_2246.field_10225, class_2246.field_10110);
      register(var0, MUD, class_2246.field_37576);
      register(var0, MUDDY_MANGROVE_ROOTS, class_2246.field_37547);
      register(
         var0,
         CONCRETE,
         class_2246.field_10107,
         class_2246.field_10210,
         class_2246.field_10585,
         class_2246.field_10242,
         class_2246.field_10542,
         class_2246.field_10421,
         class_2246.field_10434,
         class_2246.field_10038,
         class_2246.field_10172,
         class_2246.field_10308,
         class_2246.field_10206,
         class_2246.field_10011,
         class_2246.field_10439,
         class_2246.field_10367,
         class_2246.field_10058,
         class_2246.field_10458
      );
      register(var0, MOSS, class_2246.field_28681, class_2246.field_54731);
      register(var0, MOSS_CARPET, class_2246.field_28680, class_2246.field_54732);
      register(
         var0,
         LEAVES,
         class_2246.field_10503,
         class_2246.field_9988,
         class_2246.field_10539,
         class_2246.field_10335,
         class_2246.field_10098,
         class_2246.field_10035,
         class_2246.field_54714,
         class_2246.field_37551
      );
      register(var0, CHERRY_LEAVES, class_2246.field_42731);
      register(var0, AZALEA_LEAVES, class_2246.field_28673, class_2246.field_28674);
      return Collections.unmodifiableMap(var0);
   }
}
