package com.soundify.config;

public final class PitchSettings {
   public static void set(String var0, float var1, float var2) {
      ConfigStore.settings().setPitchRange(var0, var1, var2);
      SoundifyConfig.saveDebounced();
   }

   private PitchSettings() {
   }

   public static float mapCodePitch(String var0, float var1, float var2, float var3) {
      return ConfigStore.settings().mapCodePitch(var0, var1, var2, var3);
   }

   public static SoundifyConfig.PitchRange get(String var0) {
      return ConfigStore.settings().pitchRange(var0);
   }
}
