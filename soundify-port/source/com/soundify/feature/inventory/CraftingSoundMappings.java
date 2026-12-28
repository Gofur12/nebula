package com.soundify.feature.inventory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.soundify.SoundifyReborn;
import com.soundify.sound.trigger.SoundTriggers;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import net.minecraft.class_7923;

final class CraftingSoundMappings {
   private static final String RESOURCE = "/data/soundify-reborn/crafting-sounds.json";

   private static String string(JsonElement var0) {
      if (var0 != null && var0.isJsonPrimitive() && var0.getAsJsonPrimitive().isString() && !var0.getAsString().isBlank()) {
         return var0.getAsString();
      } else {
         throw new IllegalArgumentException("Expected a nonempty string");
      }
   }

   private static float number(JsonElement var0) {
      if (var0 != null && var0.isJsonPrimitive() && var0.getAsJsonPrimitive().isNumber() && Float.isFinite(var0.getAsFloat())) {
         return var0.getAsFloat();
      } else {
         throw new IllegalArgumentException("Expected a finite number");
      }
   }

   static Map<class_1792, List<CraftingSoundMappings.ResolvedAction>> resolve(List<CraftingSoundMappings.Group> var0) {
      LinkedHashMap var1 = new LinkedHashMap();

      for (CraftingSoundMappings.Group var3 : var0) {
         ArrayList var4 = new ArrayList();

         for (CraftingSoundMappings.Action var6 : var3.actions()) {
            class_3414 var7 = SoundTriggers.resolve(var6.sound());
            if (var7 == null) {
               SoundifyReborn.LOGGER.warn("Skipping crafting sound group '{}': unknown sound '{}'", var3.name(), var6.sound());
               break;
            }

            var4.add(new CraftingSoundMappings.ResolvedAction(var7, var6.volume(), var6.pitch()));
         }

         if (var4.size() == var3.actions().size()) {
            List var10 = List.copyOf(var4);

            for (String var12 : var3.items()) {
               class_2960 var8 = class_2960.method_12829(var12);
               class_1792 var9 = var8 == null ? null : (class_1792)class_7923.field_41178.method_63535(var8);
               if (var9 != null && var9 != class_1802.field_8162) {
                  var1.put(var9, var10);
               } else {
                  SoundifyReborn.LOGGER.warn("Skipping unknown crafting item '{}' in group '{}'", var12, var3.name());
               }
            }
         }
      }

      return Collections.unmodifiableMap(var1);
   }

   private CraftingSoundMappings() {
   }

   static List<CraftingSoundMappings.Group> read(Reader var0) {
      ArrayList var1 = new ArrayList();

      try {
         JsonObject var2 = JsonParser.parseReader(var0).getAsJsonObject();
         JsonElement var3 = var2.get("version");
         if (var3 == null || !var3.isJsonPrimitive() || !var3.getAsJsonPrimitive().isNumber() || var3.getAsDouble() != 1.0) {
            throw new IllegalArgumentException("Expected crafting sound schema version 1");
         }

         int var4 = 0;

         for (JsonElement var6 : var2.getAsJsonArray("groups")) {
            try {
               JsonObject var7 = var6.getAsJsonObject();
               String var8 = string(var7.get("group"));
               ArrayList var9 = new ArrayList();

               for (JsonElement var11 : var7.getAsJsonArray("items")) {
                  var9.add(string(var11));
               }

               ArrayList var18 = new ArrayList();

               for (JsonElement var12 : var7.getAsJsonArray("actions")) {
                  JsonObject var13 = var12.getAsJsonObject();
                  float var14 = number(var13.get("volume"));
                  float var15 = number(var13.get("pitch"));
                  if (var14 < 0.0F || var15 <= 0.0F) {
                     throw new IllegalArgumentException("Volume must be nonnegative and pitch positive");
                  }

                  var18.add(new CraftingSoundMappings.Action(string(var13.get("sound")), var14, var15));
               }

               if (var9.isEmpty() || var18.isEmpty()) {
                  throw new IllegalArgumentException("Items and actions must be nonempty");
               }

               var1.add(new CraftingSoundMappings.Group(var8, var9, var18));
            } catch (RuntimeException var16) {
               SoundifyReborn.LOGGER.warn("Skipping invalid crafting sound group at index {}: {}", var4, var16.getMessage());
            }

            var4++;
         }
      } catch (RuntimeException var17) {
         SoundifyReborn.LOGGER.warn("Invalid crafting sound mapping document: {}", var17.getMessage());
         return List.of();
      }

      return List.copyOf(var1);
   }

   static List<CraftingSoundMappings.Group> load() {
      InputStream var0 = CraftingSoundMappings.class.getResourceAsStream("/data/soundify-reborn/crafting-sounds.json");
      if (var0 == null) {
         SoundifyReborn.LOGGER.warn("Missing crafting sound mapping resource: {}", "/data/soundify-reborn/crafting-sounds.json");
         return List.of();
      }

      try (InputStreamReader var1 = new InputStreamReader(var0, StandardCharsets.UTF_8)) {
         return read(var1);
      } catch (Exception var6) {
         SoundifyReborn.LOGGER.warn("Could not load crafting sound mappings: {}", "/data/soundify-reborn/crafting-sounds.json", var6);
         return List.of();
      }
   }

   record Action(String sound, float volume, float pitch) {
   }

   record Group(String name, List<String> items, List<CraftingSoundMappings.Action> actions) {
      Group {
         items = List.copyOf(items);
         actions = List.copyOf(actions);
      }
   }

   record ResolvedAction(class_3414 sound, float volume, float pitch) {
   }
}
