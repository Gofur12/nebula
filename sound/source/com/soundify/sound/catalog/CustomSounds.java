package com.soundify.sound.catalog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import net.minecraft.class_7923;
import net.minecraft.class_1111.class_1112;

public final class CustomSounds {
   private static final Map<String, CustomSounds.SoundEntry> CUSTOM_SOUNDS = registerGeneratedCatalog();

   public static List<String> orphanAssets() {
      return List.of(GeneratedVanillaSoundCatalog.ORPHAN_ASSETS);
   }

   public static Collection<CustomSounds.SoundEntry> entries() {
      return CUSTOM_SOUNDS.values();
   }

   public static Collection<String> registeredIds() {
      return CUSTOM_SOUNDS.keySet();
   }

   public static boolean contains(String var0) {
      return CUSTOM_SOUNDS.containsKey(normalizeId(var0));
   }

   public static boolean isEdited(String var0) {
      return GeneratedSoundCatalog.EDIT_IDS.contains(var0);
   }

   private static float parsePitch(String[] var0, int var1) {
      return parseFloat(var0, var1, 1.0F);
   }

   public static float defaultMinPitch(String var0) {
      CustomSounds.SoundEntry var1 = entry(var0);
      return var1 == null ? 1.0F : var1.defaultMinPitch();
   }

   public static void initialize() {
      registeredIds();
   }

   public static float defaultMaxPitch(String var0) {
      CustomSounds.SoundEntry var1 = entry(var0);
      return var1 == null ? 1.0F : var1.defaultMaxPitch();
   }

   public static boolean isNew(String var0) {
      return GeneratedSoundCatalog.NEW_IDS.contains(var0);
   }

   private static class_3414 vanillaEvent(class_2960 var0) {
      class_3414 var1 = (class_3414)class_7923.field_41172.method_63535(var0);
      return var1 == null ? class_3414.method_47908(var0) : var1;
   }

   private static class_2960 parseEventIdentifier(String var0) {
      int var1 = var0.indexOf(58);
      return var1 < 0 ? SoundEventRegistry.id(var0) : class_2960.method_60655(var0.substring(0, var1), var0.substring(var1 + 1));
   }

   public static CustomSounds.SoundEntry entry(String var0) {
      return CUSTOM_SOUNDS.get(normalizeId(var0));
   }

   public static class_3414 get(String var0) {
      class_3414 var1 = byId(var0);
      if (var1 == null) {
         throw new IllegalArgumentException("Unknown EchoniX sound id: " + var0);
      } else {
         return var1;
      }
   }

   private static List<CustomSounds.SoundVariant> parseSounds(String[][] var0) {
      ArrayList var1 = new ArrayList();

      for (String[] var5 : var0) {
         if (var5.length >= 1 && var5[0] != null && !var5[0].isBlank()) {
            var1.add(
               new CustomSounds.SoundVariant(
                  var5[0],
                  parseFloat(var5, 1, 1.0F),
                  parseFloat(var5, 2, 1.0F),
                  parseInt(var5, 3, 1),
                  parseBoolean(var5, 4, false),
                  parseBoolean(var5, 5, false),
                  parseInt(var5, 6, 16),
                  parseSoundType(var5, 7)
               )
            );
         }
      }

      return var1;
   }

   private static float parseFloat(String[] var0, int var1, float var2) {
      if (var0.length > var1 && var0[var1] != null && !var0[var1].isBlank()) {
         try {
            return Float.parseFloat(var0[var1]);
         } catch (NumberFormatException var4) {
            return var2;
         }
      } else {
         return var2;
      }
   }

   private static void registerRows(Map<String, CustomSounds.SoundEntry> var0, String[][] var1, String[][][] var2) {
      for (int var3 = 0; var3 < var1.length; var3++) {
         String[] var4 = var1[var3];
         if (var4.length >= 4 && !var4[0].isBlank()) {
            String[][] var5 = var3 < var2.length ? var2[var3] : new String[0][];
            String var6 = var4[0];
            class_2960 var7 = parseEventIdentifier(var6);
            class_3414 var8 = var6.startsWith("minecraft:") ? vanillaEvent(var7) : SoundEventRegistry.register(var6);
            var0.put(
               var6,
               new CustomSounds.SoundEntry(
                  var6,
                  var4[1],
                  var4[2],
                  var4[3],
                  var4.length > 9 ? var4[9] : "",
                  parsePitch(var4, 4),
                  parsePitch(var4, 5),
                  parseFloat(var4, 6, 1.0F),
                  parseFloat(var4, 7, 1.0F),
                  var8,
                  parseSounds(var5),
                  parseBoolean(var4, 10, true),
                  parseBoolean(var4, 11, true)
               )
            );
         }
      }
   }

   public static String normalizeId(String var0) {
      if (var0 == null || var0.isBlank()) {
         return "";
      }

      if (CUSTOM_SOUNDS.containsKey(var0)) {
         return var0;
      }

      String var1 = "soundify-reborn:";
      if (var0.startsWith(var1)) {
         String var2 = var0.substring(var1.length());
         if (CUSTOM_SOUNDS.containsKey(var2)) {
            return var2;
         }
      }

      String var3 = "soundify-reborn:" + var0;
      return CUSTOM_SOUNDS.containsKey(var3) ? var3 : var0;
   }

   private static class_1112 parseSoundType(String[] var0, int var1) {
      if (var0.length > var1 && var0[var1] != null && !var0[var1].isBlank()) {
         class_1112 var2 = class_1112.method_4773(var0[var1]);
         return var2 == null ? class_1112.field_5474 : var2;
      } else {
         return class_1112.field_5474;
      }
   }

   private static Map<String, CustomSounds.SoundEntry> registerGeneratedCatalog() {
      LinkedHashMap var0 = new LinkedHashMap();
      registerRows(var0, GeneratedSoundCatalog.ENTRIES, GeneratedSoundCatalog.SOUNDS);
      registerRows(var0, GeneratedVanillaSoundCatalog.ENTRIES, GeneratedVanillaSoundCatalog.SOUNDS);
      return Collections.unmodifiableMap(var0);
   }

   private static int parseInt(String[] var0, int var1, int var2) {
      if (var0.length > var1 && var0[var1] != null && !var0[var1].isBlank()) {
         try {
            return Integer.parseInt(var0[var1]);
         } catch (NumberFormatException var4) {
            return var2;
         }
      } else {
         return var2;
      }
   }

   private static boolean parseBoolean(String[] var0, int var1, boolean var2) {
      return var0.length > var1 && var0[var1] != null && !var0[var1].isBlank() ? Boolean.parseBoolean(var0[var1]) : var2;
   }

   public static class_3414 byId(String var0) {
      CustomSounds.SoundEntry var1 = CUSTOM_SOUNDS.get(normalizeId(var0));
      return var1 == null ? null : var1.event();
   }

   private CustomSounds() {
   }

   public record SoundEntry(
      String id,
      String soundPath,
      String category,
      String group,
      String name,
      float defaultMinPitch,
      float defaultMaxPitch,
      float defaultMinVolume,
      float defaultMaxVolume,
      class_3414 event,
      List<CustomSounds.SoundVariant> sounds,
      boolean direction,
      boolean underwater
   ) {
      public String eventPath() {
         int var1 = this.id.indexOf(58);
         return var1 < 0 ? this.id : this.id.substring(var1 + 1);
      }

      public boolean vanilla() {
         return this.id.startsWith("minecraft:");
      }

      public SoundEntry {
         name = name == null ? "" : name.trim();
         sounds = List.copyOf(sounds);
      }

      public SoundEntry(
         String var1,
         String var2,
         String var3,
         String var4,
         float var5,
         float var6,
         float var7,
         float var8,
         class_3414 var9,
         List<CustomSounds.SoundVariant> var10
      ) {
         this(var1, var2, var3, var4, "", var5, var6, var7, var8, var9, var10);
      }

      public String defaultVariantNamespace() {
         return this.vanilla() ? "minecraft" : "soundify-reborn";
      }

      public SoundEntry(
         String var1,
         String var2,
         String var3,
         String var4,
         String var5,
         float var6,
         float var7,
         float var8,
         float var9,
         class_3414 var10,
         List<CustomSounds.SoundVariant> var11
      ) {
         this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, true, true);
      }
   }

   public record SoundVariant(String name, float volume, float pitch, int weight, boolean stream, boolean preload, int attenuationDistance, class_1112 type) {
   }
}
