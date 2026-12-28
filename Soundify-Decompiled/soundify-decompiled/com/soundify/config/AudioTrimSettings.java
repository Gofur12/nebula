package com.soundify.config;

import java.nio.file.Path;

public final class AudioTrimSettings {
   public static void set(Path var0, float var1, float var2, float var3, float var4) {
      ConfigStore.settings().setCustomSoundTrim(var0, var1, var2, var3, var4);
      SoundifyConfig.saveDebounced();
   }

   private AudioTrimSettings() {
   }

   public static SoundifyConfig.AudioTrim get(Path var0) {
      return ConfigStore.settings().customSoundTrim(var0);
   }
}
