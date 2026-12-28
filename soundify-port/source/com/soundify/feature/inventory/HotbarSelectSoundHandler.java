package com.soundify.feature.inventory;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_3414;
import net.minecraft.class_7923;

@Environment(EnvType.CLIENT)
public class HotbarSelectSoundHandler {
   private static final SoundPitch SELECT_PITCH = new SoundPitch(0.7F, 1.2F);
   private static final HotbarSelectSoundHandler INSTANCE = new HotbarSelectSoundHandler();
   private static final Map<class_1792, String> DIRECT_ITEM_SOUND_IDS = createDirectItemSoundIds();
   private static final String DEFAULT_SELECT_SOUND_ID = "default_select";
   private static final List<HotbarSelectSoundHandler.ItemSoundRule> FALLBACK_RULES = List.of(
      rule(var0 -> var0.itemId().equals("enchanted_book"), "paper_select"),
      rule(var0 -> isMapItemId(var0.itemId()), "paper_select"),
      rule(var0 -> var0.itemId().contains("_sword"), var0 -> var0.item() == class_1802.field_8091 ? "wooden_tool_select" : "sword_select"),
      rule(var0 -> var0.itemId().endsWith("_spear") || var0.itemId().equals("spear"), "spear_select"),
      rule(var0 -> isPotionContainer(var0.item()), "potion_select"),
      rule(var0 -> isCopperTool(var0.itemId()), "metal_tool_select"),
      rule(var0 -> isWoodenTool(var0.item()), "wooden_tool_select"),
      rule(var0 -> isMetalTool(var0.item()), "metal_tool_select")
   );

   private static boolean isMapItemId(String var0) {
      return var0.equals("map") || var0.equals("filled_map") || var0.endsWith("_map") || var0.contains("_map_");
   }

   private static boolean isPotionContainer(class_1792 var0) {
      return var0 == class_1802.field_8574 || var0 == class_1802.field_8436 || var0 == class_1802.field_8150 || var0 == class_1802.field_50140;
   }

   private static void playRandomSelect(class_1657 var0, class_3414 var1) {
      if (var0 != null && var1 != null) {
         float var2 = SELECT_PITCH.next();
         SoundPlayback.playOnPlayerConfigured(var0, var1, 0.75F, SELECT_PITCH.applyForSound(var1.comp_3319().toString(), var2));
      }
   }

   public static HotbarSelectSoundHandler getInstance() {
      return INSTANCE;
   }

   private static class_1792[] redstoneItems() {
      return new class_1792[]{
         class_1802.field_8566,
         class_1802.field_8721,
         class_1802.field_8592,
         class_1802.field_8391,
         class_1802.field_8707,
         class_1802.field_8779,
         class_1802.field_8047,
         class_1802.field_8173,
         class_1802.field_8886,
         class_1802.field_37527,
         class_1802.field_42704,
         class_1802.field_40221,
         class_1802.field_54616,
         class_1802.field_21993,
         class_1802.field_21994,
         class_1802.field_8667,
         class_1802.field_23835,
         class_1802.field_8781,
         class_1802.field_8780,
         class_1802.field_8048,
         class_1802.field_8174,
         class_1802.field_8887,
         class_1802.field_8605,
         class_1802.field_8531,
         class_1802.field_37530,
         class_1802.field_42701,
         class_1802.field_40223,
         class_1802.field_54615,
         class_1802.field_22004,
         class_1802.field_22005,
         class_1802.field_23834
      };
   }

   public static boolean isBookPaperOrMap(class_1792 var0) {
      return var0 == class_1802.field_8529
         || var0 == class_1802.field_8598
         || var0 == class_1802.field_8674
         || var0 == class_1802.field_8360
         || var0 == class_1802.field_8407
         || var0 == class_1802.field_8895
         || var0 == class_1802.field_8204;
   }

   private static String resolveCustomSoundId(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         class_1792 var1 = var0.method_7909();
         String var2 = DIRECT_ITEM_SOUND_IDS.get(var1);
         if (var2 != null) {
            return var2;
         }

         HotbarSelectSoundHandler.ItemContext var3 = new HotbarSelectSoundHandler.ItemContext(var1, class_7923.field_41178.method_10221(var1).method_12832());

         for (HotbarSelectSoundHandler.ItemSoundRule var5 : FALLBACK_RULES) {
            if (var5.matches(var3)) {
               return var5.soundId(var3);
            }
         }

         return null;
      } else {
         return "default_select";
      }
   }

   private static class_3414 resolveSelectSound(class_1799 var0) {
      String var1 = resolveCustomSoundId(var0);
      if (var1 != null) {
         return SoundTriggers.get(var1);
      } else {
         return var0 != null && !var0.method_7960() ? SoundTriggers.get("default_select") : SoundTriggers.get("default_select");
      }
   }

   private static boolean isCopperTool(String var0) {
      return var0.contains("copper_shovel") || var0.contains("copper_axe") || var0.contains("copper_pickaxe") || var0.contains("copper_hoe");
   }

   private static void addAll(Map<class_1792, String> var0, String var1, class_1792... var2) {
      for (class_1792 var6 : var2) {
         var0.put(var6, var1);
      }
   }

   private static Map<class_1792, String> createDirectItemSoundIds() {
      LinkedHashMap var0 = new LinkedHashMap();
      addAll(var0, "clock_select", class_1802.field_8557);
      addAll(var0, "compass_select", class_1802.field_8251, class_1802.field_38747);
      addAll(
         var0,
         "water_select",
         class_1802.field_8705,
         class_1802.field_8666,
         class_1802.field_8714,
         class_1802.field_8478,
         class_1802.field_8108,
         class_1802.field_28354,
         class_1802.field_37533
      );
      addAll(var0, "lava_select", class_1802.field_8187);
      addAll(var0, "shear_select", class_1802.field_8868);
      addAll(var0, "pearl_select", class_1802.field_8634, class_1802.field_8449);
      addAll(var0, "fireball_select", class_1802.field_8814);
      addAll(var0, "flint_select", class_1802.field_8884);
      addAll(var0, "bow_select", class_1802.field_8102);
      addAll(var0, "fishing_rod_select", class_1802.field_8378, class_1802.field_8184, class_1802.field_23254);
      addAll(var0, "potion_select", class_1802.field_8287, class_1802.field_20417);
      addAll(var0, "redstone_select", redstoneItems());
      addAll(var0, "lever_select", class_1802.field_8865, class_1802.field_8366);
      addAll(var0, "mace_select", class_1802.field_49814);
      addAll(var0, "trident_select", class_1802.field_8547);
      addAll(var0, "crossbow_select", class_1802.field_8399);
      addAll(var0, "end_crystal_select", class_1802.field_8301);
      addAll(
         var0,
         "paper_select",
         class_1802.field_8529,
         class_1802.field_8598,
         class_1802.field_8674,
         class_1802.field_8360,
         class_1802.field_8407,
         class_1802.field_8895,
         class_1802.field_8204
      );
      addAll(var0, "spyglass_select", class_1802.field_27070);
      addAll(var0, "brush_select", class_1802.field_42716);
      addAll(var0, "elytra_select", class_1802.field_8833);
      addAll(var0, "shield_select", class_1802.field_8255);
      return Map.copyOf(var0);
   }

   public static void playItemSelectSound(class_1657 var0, class_1799 var1) {
      playRandomSelect(var0, resolveSelectSound(var1));
   }

   private static boolean isMetalTool(class_1792 var0) {
      return var0 == class_1802.field_8431
         || var0 == class_1802.field_8062
         || var0 == class_1802.field_8387
         || var0 == class_1802.field_8776
         || var0 == class_1802.field_8528
         || var0 == class_1802.field_8609
         || var0 == class_1802.field_8475
         || var0 == class_1802.field_8403
         || var0 == class_1802.field_8699
         || var0 == class_1802.field_8371
         || var0 == class_1802.field_8303
         || var0 == class_1802.field_8825
         || var0 == class_1802.field_8335
         || var0 == class_1802.field_8322
         || var0 == class_1802.field_8845
         || var0 == class_1802.field_8527
         || var0 == class_1802.field_8556
         || var0 == class_1802.field_8377
         || var0 == class_1802.field_8250
         || var0 == class_1802.field_8802
         || var0 == class_1802.field_22026
         || var0 == class_1802.field_22025
         || var0 == class_1802.field_22024
         || var0 == class_1802.field_22023
         || var0 == class_1802.field_22022;
   }

   private static HotbarSelectSoundHandler.ItemSoundRule rule(Predicate<HotbarSelectSoundHandler.ItemContext> var0, String var1) {
      return new HotbarSelectSoundHandler.ItemSoundRule(var0, var1x -> var1);
   }

   private static boolean isWoodenTool(class_1792 var0) {
      return var0 == class_1802.field_8167
         || var0 == class_1802.field_8406
         || var0 == class_1802.field_8647
         || var0 == class_1802.field_8876
         || var0 == class_1802.field_8091;
   }

   private static HotbarSelectSoundHandler.ItemSoundRule rule(
      Predicate<HotbarSelectSoundHandler.ItemContext> var0, Function<HotbarSelectSoundHandler.ItemContext, String> var1
   ) {
      return new HotbarSelectSoundHandler.ItemSoundRule(var0, var1);
   }

   private record ItemContext(class_1792 item, String itemId) {
   }

   private record ItemSoundRule(Predicate<HotbarSelectSoundHandler.ItemContext> matches, Function<HotbarSelectSoundHandler.ItemContext, String> soundId) {
      private boolean matches(HotbarSelectSoundHandler.ItemContext var1) {
         return this.matches.test(var1);
      }

      private String soundId(HotbarSelectSoundHandler.ItemContext var1) {
         return this.soundId.apply(var1);
      }
   }
}
