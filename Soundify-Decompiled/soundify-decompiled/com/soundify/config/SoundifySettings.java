package com.soundify.config;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SoundifySettings {
   private final SoundifyConfig config;

   public void setReplacementSoundIds(String var1, Collection<String> var2) {
      this.config.setReplacementCustomSounds(var1, var2);
   }

   public float volumeMultiplier(String var1) {
      return this.config.getVolumeMultiplier(var1);
   }

   public Map<String, List<String>> replacementSources() {
      return snapshot(this.config.replacementSources());
   }

   public List<String> replacementSoundIds(String var1) {
      return this.config.getReplacementCustomSoundIds(var1);
   }

   public String customSoundFolder(String var1) {
      return this.config.getCustomSoundFolder(var1);
   }

   public float samplePitch(String var1) {
      return this.config.samplePitch(var1);
   }

   public Map<String, String> customSoundFolders() {
      return snapshot(this.config.customSoundFolders());
   }

   public String replacementSoundId(String var1) {
      return this.config.getReplacementCustomSoundId(var1);
   }

   public SoundifyConfig.AudioTrim customSoundTrim(Path var1) {
      return this.config.getCustomSoundTrim(var1);
   }

   public Map<String, String> replacementFolders() {
      return snapshot(this.config.replacementFolders());
   }

   public void setPitchRange(String var1, float var2, float var3) {
      this.config.setPitchRange(var1, var2, var3);
   }

   public void setVolume(String var1, int var2) {
      this.config.setVolume(var1, var2);
   }

   public void setCustomSoundTrim(Path var1, float var2, float var3, float var4, float var5) {
      this.config.setCustomSoundTrim(var1, var2, var3, var4, var5);
   }

   public int volume(String var1) {
      return this.config.getVolume(var1);
   }

   public float mapCodePitch(String var1, float var2, float var3, float var4) {
      return this.config.mapCodePitch(var1, var2, var3, var4);
   }

   public SoundifyConfig.PitchRange pitchRange(String var1) {
      return this.config.getPitchRange(var1);
   }

   private static <K, V> Map<K, V> snapshot(Map<K, V> var0) {
      return Collections.unmodifiableMap(new LinkedHashMap<>(var0));
   }

   SoundifySettings(SoundifyConfig var1) {
      this.config = var1;
   }

   public int replacementHash() {
      return this.replacementSources().hashCode();
   }
}
