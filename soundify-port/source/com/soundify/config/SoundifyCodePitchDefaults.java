package com.soundify.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SoundifyCodePitchDefaults {
   private static final Map<String, SoundifyConfig.PitchRange> RANDOM_RANGES;
   private static final Map<String, SoundifyConfig.PitchRange> RANGES;

   public static SoundifyConfig.PitchRange range(String var0) {
      String var1 = SoundifyConfig.storageKeyForInternalUse(var0);
      return RANGES.get(var1);
   }

   private static void addRandom(Map<String, SoundifyConfig.PitchRange> var0, Map<String, SoundifyConfig.PitchRange> var1, String var2, float var3, float var4) {
      add(var0, var2, var3, var4);
      add(var1, var2, var3, var4);
   }

   static {
      LinkedHashMap var0 = new LinkedHashMap();
      LinkedHashMap var1 = new LinkedHashMap();
      addRandom(var0, var1, "water_crawl", 0.9F, 1.1F);
      addRandom(var0, var1, "headhit", 0.9F, 1.1F);
      addRandom(var0, var1, "elytra_use", 0.9F, 1.1F);
      addRandom(var0, var1, "hold_item", 0.8F, 1.3F);
      addRandom(var0, var1, "place_inventory_slot", 0.9F, 1.1F);
      addRandom(var0, var1, "swap_hand", 0.9F, 1.1F);
      addRandom(var0, var1, "reject", 0.95F, 1.05F);
      addRandom(var0, var1, "accept", 0.95F, 1.05F);
      addRandom(var0, var1, "player_jumpboost", 0.8F, 1.0F);
      addRandom(var0, var1, "sneak", 0.8F, 1.2F);
      addRandom(var0, var1, "stand", 0.8F, 1.2F);
      addRandom(var0, var1, "mace_windup", 0.9F, 1.1F);
      addRandom(var0, var1, "mace_attack", 0.9F, 1.1F);
      addRandom(var0, var1, "shield_use", 0.9F, 1.1F);
      addRandom(var0, var1, "sweep_attack", 0.9F, 1.1F);
      addRandom(var0, var1, "metal_dig", 0.7F, 1.1F);
      addRandom(var0, var1, "crystal_boom", 0.95F, 1.1F);
      addRandom(var0, var1, "type", 0.8F, 1.1F);
      addRandom(var0, var1, "backtype", 0.8F, 1.1F);
      addRandom(var0, var1, "arrow_hit", 0.9F, 1.1F);
      addRandom(var0, var1, "flame_hit", 0.9F, 1.1F);
      add(var0, "arrow_hit_player", 1.0F, 2.0F);
      RANGES = Collections.unmodifiableMap(var0);
      RANDOM_RANGES = Collections.unmodifiableMap(var1);
   }

   public static boolean contains(String var0) {
      return range(var0) != null;
   }

   public static SoundifyConfig.PitchRange randomRange(String var0) {
      String var1 = SoundifyConfig.storageKeyForInternalUse(var0);
      return RANDOM_RANGES.get(var1);
   }

   public static boolean isDynamic(String var0) {
      return contains(var0) && randomRange(var0) == null;
   }

   private static void add(Map<String, SoundifyConfig.PitchRange> var0, String var1, float var2, float var3) {
      var0.put(var1, new SoundifyConfig.PitchRange(var2, var3));
   }

   private SoundifyCodePitchDefaults() {
   }

   public static Map<String, SoundifyConfig.PitchRange> ranges() {
      return RANGES;
   }
}
