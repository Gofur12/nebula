package com.soundify.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class ReplacementSettings {
   private ReplacementSettings() {
   }

   public static void setSoundId(String var0, String var1) {
      ConfigStore.settings().setReplacementSoundIds(var0, var1 == null ? List.of() : List.of(var1));
      SoundifyConfig.saveDebounced();
   }

   public static List<String> soundIds(String var0) {
      return ConfigStore.settings().replacementSoundIds(var0);
   }

   public static String soundId(String var0) {
      return ConfigStore.settings().replacementSoundId(var0);
   }

   public static String customFolder(String var0) {
      return ConfigStore.settings().customSoundFolder(var0);
   }

   public static Map<String, String> folders() {
      return ConfigStore.settings().replacementFolders();
   }

   public static void setSoundIds(String var0, Collection<String> var1) {
      ConfigStore.settings().setReplacementSoundIds(var0, var1);
      SoundifyConfig.saveDebounced();
   }
}
