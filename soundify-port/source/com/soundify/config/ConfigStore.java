package com.soundify.config;

public final class ConfigStore {
   public static void load() {
      SoundifyConfig.load();
   }

   public static SoundifySettings settings() {
      return new SoundifySettings(SoundifyConfig.get());
   }

   public static void apply(SoundifyConfig var0) {
      SoundifyConfig.apply(var0);
   }

   public static void save() {
      SoundifyConfig.save();
   }

   public static void saveDebounced() {
      SoundifyConfig.saveDebounced();
   }

   private ConfigStore() {
   }

   public static SoundifyConfig current() {
      return SoundifyConfig.get();
   }
}
