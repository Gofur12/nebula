package com.soundify.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.soundify.SoundifyReborn;
import com.soundify.client.SoundifyClientScheduler;
import com.soundify.sound.catalog.CustomSounds;
import com.soundify.sound.catalog.SoundEventRegistry;
import com.soundify.sound.replacement.CustomSoundReplacements;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;
import net.minecraft.class_5819;

public final class SoundifyConfig {
   public static final int DEFAULT_SWING_SOUND_COOLDOWN_MS = 150;
   public String activeProfileName;
   public static final int MAX_SWING_SOUND_COOLDOWN_MS = 500;
   public boolean underwaterAudioEnabled;
   public float underwaterPitchReduction;
   public Map<String, String> soundReplacements;
   public static final float MAX_PITCH = 2.0F;
   public int guiScale;
   public boolean showJoinSuggestion;
   public boolean followVanillaGuiScale;
   public static final int MIN_SWING_SOUND_COOLDOWN_MS = 100;
   public boolean craftingSoundsEnabled;
   private static SoundifyConfig instance = new SoundifyConfig();
   public float underwaterPitch;
   public static final int DEFAULT_VOLUME = 100;
   public static final int DEFAULT_UNDERWATER_BASS_REVERB_STRENGTH = 100;
   private static final Pattern INVALID_CUSTOM_SOUND_ID_CHARS = Pattern.compile("[^a-z0-9._-]");
   public String uiLanguage;
   public static final float MIN_UNDERWATER_PITCH_REDUCTION = 0.1F;
   public static final String ORIGINAL_REPLACEMENT = "";
   public static final int MIN_UNDERWATER_BASS_REVERB_STRENGTH = 0;
   public static final float UNDERWATER_PITCH_REDUCTION_STEP = 0.1F;
   public static final String LANGUAGE_VI_VN = "vi_vn";
   public int underwaterLowpassStrength;
   public int wideReverbStrength;
   private static final float PITCH_EPSILON = 1.0E-4F;
   public static final int MIN_KILLSTREAK_TIMEOUT_SECONDS = 10;
   public boolean wideReverbEnabled;
   public static final String LANGUAGE_EN_US = "en_us";
   public int killstreakTimeoutSeconds;
   public static final float DEFAULT_UNDERWATER_PITCH_REDUCTION = 0.3F;
   public int swingSoundCooldownMs;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   public static final int DEFAULT_WIDE_REVERB_STRENGTH = 100;
   public Map<String, SoundifyConfig.AudioTrim> customSoundTrims;
   public static final float MAX_UNDERWATER_PITCH_REDUCTION = 1.0F;
   public Map<String, List<String>> soundReplacementSelections;
   public boolean killstreakEnabled;
   private static long pendingSaveVersion;
   public int underwaterBassReverbStrength;
   public static final float MIN_PITCH = 0.0F;
   public String replacementEditorSoundId;
   private static final Path CONFIG_PATH = resolveConfigPath();
   public static final int MAX_KILLSTREAK_TIMEOUT_SECONDS = 120;
   public static final int MAX_UNDERWATER_LOWPASS_STRENGTH = 200;
   public static final int MAX_WIDE_REVERB_STRENGTH = 200;
   public static final int MIN_WIDE_REVERB_STRENGTH = 0;
   public static final int DEFAULT_UNDERWATER_LOWPASS_STRENGTH = 100;
   public ReverbSettings reverb;
   public static final int MAX_UNDERWATER_BASS_REVERB_STRENGTH = 200;
   public Map<String, String> customSoundFolders;
   public Map<String, Integer> soundVolumes = new LinkedHashMap<>();
   public Map<String, SoundifyConfig.PitchRange> soundPitches = new LinkedHashMap<>();
   public static final int DEFAULT_KILLSTREAK_TIMEOUT_SECONDS = 30;
   public static final int MIN_UNDERWATER_LOWPASS_STRENGTH = 0;

   private void ensureCollections() {
      this.volumes();
      this.pitches();
      this.replacements();
      this.replacementSelections();
      this.customSounds();
      this.trims();
      this.deduplicateCustomSounds();
      if (this.replacementEditorSoundId == null) {
         this.replacementEditorSoundId = "";
      }

      if (this.activeProfileName == null) {
         this.activeProfileName = "";
      }

      this.uiLanguage = normalizeUiLanguage(this.uiLanguage);
      this.guiScale = this.guiScale();
      this.underwaterLowpassStrength = clampUnderwaterLowpassStrength(this.underwaterLowpassStrength);
      this.underwaterBassReverbStrength = clampUnderwaterBassReverbStrength(this.underwaterBassReverbStrength);
      if (this.underwaterPitchReduction == 0.3F && this.underwaterPitch > this.underwaterPitchReduction) {
         this.underwaterPitchReduction = 1.0F - this.underwaterPitch;
      }

      this.underwaterPitchReduction = sanitizeUnderwaterPitchReduction(this.underwaterPitchReduction);
      this.underwaterPitch = 1.0F - this.underwaterPitchReduction;
      this.wideReverbStrength = clampWideReverbStrength(this.wideReverbStrength);
      this.swingSoundCooldownMs = clampSwingSoundCooldown(this.swingSoundCooldownMs);
      this.killstreakTimeoutSeconds = clampKillstreakTimeout(this.killstreakTimeoutSeconds);
   }

   public int underwaterBassReverbStrength() {
      return clampUnderwaterBassReverbStrength(this.underwaterBassReverbStrength);
   }

   public List<String> getReplacementSources(String var1) {
      List var2 = this.getReplacementCustomSoundIds(var1);
      if (!var2.isEmpty()) {
         return var2.stream().map(this::getCustomSoundFolder).filter(var0 -> !var0.isBlank()).distinct().toList();
      }

      String var3 = this.getReplacementFolder(var1);
      return var3.isBlank() ? List.of() : List.of(var3);
   }

   public boolean killstreakEnabled() {
      return this.killstreakEnabled;
   }

   public void setCraftingSoundsEnabled(boolean var1) {
      this.craftingSoundsEnabled = var1;
   }

   public float underwaterBassReverbStrengthMultiplier() {
      return this.underwaterBassReverbStrength() / 100.0F;
   }

   private void deduplicateCustomSounds() {
      Map var1 = this.customSounds();
      if (!var1.isEmpty()) {
         LinkedHashMap var2 = new LinkedHashMap();
         LinkedHashMap var3 = new LinkedHashMap();
         LinkedHashMap var4 = new LinkedHashMap();

         for (Entry var6 : var1.entrySet()) {
            String var7 = (String)var6.getKey();
            String var8 = (String)var6.getValue();
            String var9 = normalizeFolder(var8);
            if (var7 != null && !var7.isBlank() && !var9.isBlank()) {
               String var10 = (String)var2.get(var9);
               if (var10 == null) {
                  var2.put(var9, var7);
                  var4.put(var7, var8);
               } else {
                  var3.put(var7, var10);
               }
            }
         }

         if (!var3.isEmpty() || var4.size() != var1.size()) {
            this.customSoundFolders = var4;

            for (Entry var12 : var3.entrySet()) {
               this.replaceCustomSoundReferences((String)var12.getKey(), (String)var12.getValue());
            }
         }
      }
   }

   public static String storageKeyForInternalUse(String var0) {
      if (var0 != null && var0.startsWith("soundify-reborn:")) {
         return var0.substring("soundify-reborn:".length());
      } else {
         return var0 == null ? "" : var0;
      }
   }

   public boolean wideReverbEnabled() {
      return this.wideReverbEnabled;
   }

   public static SoundifyConfig get() {
      return instance;
   }

   public float sampleCodePitch(String var1, class_5819 var2) {
      rejectDynamicCodePitch(var1);
      return sample(this.getPitchRange(var1), var2);
   }

   public boolean underwaterAudioEnabled() {
      return this.underwaterAudioEnabled;
   }

   private static int clampUnderwaterLowpassStrength(int var0) {
      return Math.max(0, Math.min(200, var0));
   }

   public void setCustomSoundFolder(String var1, String var2) {
      if (var1 != null && !var1.isBlank() && var2 != null && !var2.isBlank()) {
         String var3 = this.customSoundIdForFolder(var2);
         if (!var3.isBlank() && !var3.equals(var1)) {
            this.replaceCustomSoundReferences(var1, var3);
            this.customSounds().remove(var1);
            CustomSoundReplacements.invalidateReplacementCache();
         } else {
            this.customSounds().put(var1, var2);
            this.deduplicateCustomSounds();
            CustomSoundReplacements.invalidateReplacementCache();
         }
      }
   }

   public void setUiLanguage(String var1) {
      this.uiLanguage = normalizeUiLanguage(var1);
   }

   public void setReplacementCustomSounds(String var1, Collection<String> var2) {
      String var3 = storageKey(var1);
      List var4 = var2 == null ? List.of() : var2.stream().filter(var1x -> var1x != null && this.customSounds().containsKey(var1x)).distinct().toList();
      if (var4.isEmpty()) {
         this.clearReplacement(var3);
      } else {
         this.replacements().remove(var1);
         this.replacementSelections().remove(var1);
         this.replacements().put(var3, (String)var4.getFirst());
         this.replacementSelections().put(var3, var4);
         CustomSoundReplacements.invalidateReplacementCache();
      }
   }

   public static void load() {
      if (!Files.isRegularFile(CONFIG_PATH)) {
         instance = new SoundifyConfig();
         CustomSoundReplacements.invalidateReplacementCache();
         save();
      } else {
         try (BufferedReader var0 = Files.newBufferedReader(CONFIG_PATH)) {
            SoundifyConfig var1 = (SoundifyConfig)GSON.fromJson(var0, SoundifyConfig.class);
            instance = var1 == null ? new SoundifyConfig() : var1;
            instance.ensureCollections();
            CustomSoundReplacements.invalidateReplacementCache();
         } catch (Exception var5) {
            SoundifyReborn.LOGGER.warn("Failed to load Soundify config, using defaults", var5);
            instance = new SoundifyConfig();
            CustomSoundReplacements.invalidateReplacementCache();
         }
      }
   }

   public boolean followVanillaGuiScale() {
      return this.followVanillaGuiScale;
   }

   private Map<String, List<String>> replacementSelections() {
      if (this.soundReplacementSelections == null) {
         this.soundReplacementSelections = new LinkedHashMap<>();
      }

      return this.soundReplacementSelections;
   }

   public boolean craftingSoundsEnabled() {
      return this.craftingSoundsEnabled;
   }

   public boolean showJoinSuggestion() {
      return this.showJoinSuggestion;
   }

   public void setWideReverbEnabled(boolean var1) {
      this.wideReverbEnabled = var1;
   }

   public void setVolume(String var1, int var2) {
      int var3 = Math.max(0, Math.min(100, var2));
      String var4 = storageKey(var1);
      if (var3 == 100) {
         this.volumes().remove(var4);
         this.volumes().remove(var1);
      } else {
         this.volumes().put(var4, var3);
      }
   }

   public int underwaterLowpassStrength() {
      return clampUnderwaterLowpassStrength(this.underwaterLowpassStrength);
   }

   public String getCustomSoundFolder(String var1) {
      return this.customSounds().getOrDefault(var1, "");
   }

   public float wideReverbStrengthMultiplier() {
      return this.wideReverbStrength() / 100.0F;
   }

   public static void save() {
      pendingSaveVersion++;

      try {
         Files.createDirectories(CONFIG_PATH.getParent());
         get().ensureCollections();

         try (BufferedWriter var0 = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(get(), var0);
         }
      } catch (IOException var5) {
         SoundifyReborn.LOGGER.warn("Failed to save Soundify config", var5);
      }
   }

   private static int clampWideReverbStrength(int var0) {
      return Math.max(0, Math.min(200, var0));
   }

   public String getReplacementCustomSoundId(String var1) {
      List var2 = this.getReplacementCustomSoundIds(var1);
      return var2.isEmpty() ? "" : (String)var2.getFirst();
   }

   public int getVolume(String var1) {
      String var2 = storageKey(var1);
      Integer var3 = this.volumes().get(var2);
      if (var3 == null && var1 != null && !var2.equals(var1)) {
         var3 = this.volumes().get(var1);
      }

      return var3 == null ? 100 : var3;
   }

   public void setKillstreakEnabled(boolean var1) {
      this.killstreakEnabled = var1;
   }

   private void replaceCustomSoundReferences(String var1, String var2) {
      this.replacements().replaceAll((var2x, var3) -> var1.equals(var3) ? var2 : var3);
      this.replacementSelections()
         .replaceAll((var2x, var3) -> var3 == null ? List.of() : var3.stream().map(var2xx -> var1.equals(var2xx) ? var2 : var2xx).distinct().toList());
   }

   public float underwaterLowpassStrengthMultiplier() {
      return this.underwaterLowpassStrength() / 100.0F;
   }

   public float samplePitchMultiplier(String var1) {
      String var2 = storageKey(var1);
      SoundifyConfig.PitchRange var3 = this.pitches().get(var2);
      if (var3 == null && var1 != null && !var2.equals(var1)) {
         var3 = this.pitches().get(var1);
      }

      if (var3 == null) {
         return 1.0F;
      }

      SoundifyConfig.PitchRange var4 = sanitizePitchRange(var3.min, var3.max);
      float var5 = sample(var4);
      float var6 = defaultPitchCenter(var1);
      return var6 <= 1.0E-4F ? var5 : var5 / var6;
   }

   public void setShowJoinSuggestion(boolean var1) {
      this.showJoinSuggestion = var1;
   }

   private static String normalizeUiLanguage(String var0) {
      if (var0 != null && !var0.isBlank() && !"auto".equalsIgnoreCase(var0)) {
         return "vi_vn".equalsIgnoreCase(var0) ? "vi_vn" : "en_us";
      }

      class_310 var1 = class_310.method_1551();
      String var2 = var1 != null && var1.field_1690 != null ? var1.field_1690.field_1883 : "en_us";
      return "vi_vn".equalsIgnoreCase(var2) ? "vi_vn" : "en_us";
   }

   private static boolean samePitch(float var0, float var1) {
      return Math.abs(var0 - var1) < 1.0E-4F;
   }

   public static void apply(SoundifyConfig var0) {
      instance = var0 == null ? new SoundifyConfig() : var0;
      instance.ensureCollections();
      CustomSoundReplacements.invalidateReplacementCache();
   }

   public void setUnderwaterBassReverbStrength(int var1) {
      this.underwaterBassReverbStrength = clampUnderwaterBassReverbStrength(var1);
   }

   public float mapCodePitchOverride(String var1, float var2, float var3, float var4) {
      return !this.hasPitchOverride(var1) ? var2 : this.mapCodePitch(var1, var2, var3, var4);
   }

   public ReverbSettings reverb() {
      if (this.reverb == null) {
         this.reverb = new ReverbSettings();
      }

      return this.reverb;
   }

   public void setPitchRange(String var1, float var2, float var3) {
      SoundifyConfig.PitchRange var4 = sanitizePitchRange(var2, var3);
      SoundifyConfig.PitchRange var5 = defaultPitchRange(var1);
      String var6 = storageKey(var1);
      if (samePitch(var4.min, var5.min) && samePitch(var4.max, var5.max)) {
         this.pitches().remove(var6);
         this.pitches().remove(var1);
      } else {
         this.pitches().put(var6, var4);
      }
   }

   public void setReplacementEditorSoundId(String var1) {
      this.replacementEditorSoundId = var1 == null ? "" : var1;
   }

   public SoundifyConfig() {
      this.soundReplacements = new LinkedHashMap<>();
      this.soundReplacementSelections = new LinkedHashMap<>();
      this.customSoundFolders = new LinkedHashMap<>();
      this.customSoundTrims = new LinkedHashMap<>();
      this.replacementEditorSoundId = "";
      this.activeProfileName = "";
      this.uiLanguage = "";
      this.followVanillaGuiScale = true;
      this.guiScale = 2;
      this.showJoinSuggestion = true;
      this.craftingSoundsEnabled = true;
      this.killstreakEnabled = true;
      this.underwaterAudioEnabled = true;
      this.wideReverbEnabled = true;
      this.underwaterLowpassStrength = 100;
      this.underwaterBassReverbStrength = 100;
      this.underwaterPitch = 0.3F;
      this.underwaterPitchReduction = 0.3F;
      this.wideReverbStrength = 100;
      this.reverb = new ReverbSettings();
      this.swingSoundCooldownMs = 150;
      this.killstreakTimeoutSeconds = 30;
   }

   private static float sanitizeUnderwaterPitchReduction(float var0) {
      float var1 = Float.isFinite(var0) ? var0 : 0.3F;
      float var2 = Math.max(0.1F, Math.min(1.0F, var1));
      return Math.round(var2 / 0.1F) * 0.1F;
   }

   private static Path resolveConfigPath() {
      try {
         Path var0 = FabricLoader.getInstance().getConfigDir();
         if (var0 != null) {
            return var0.resolve("soundify-reborn.json");
         }
      } catch (RuntimeException var1) {
      }

      return Path.of("config").resolve("soundify-reborn.json");
   }

   public String customSoundIdForFolder(String var1) {
      this.deduplicateCustomSounds();
      String var2 = normalizeFolder(var1);
      if (var2.isBlank()) {
         return "";
      }

      for (Entry var4 : this.customSounds().entrySet()) {
         if (var2.equals(normalizeFolder((String)var4.getValue()))) {
            return (String)var4.getKey();
         }
      }

      return "";
   }

   public float getVolumeMultiplier(String var1) {
      return this.getVolume(var1) / 100.0F;
   }

   private static void rejectDynamicCodePitch(String var0) {
      if (SoundifyCodePitchDefaults.isDynamic(var0)) {
         throw new IllegalArgumentException("Dynamic code pitch must be mapped, not randomly sampled: " + var0);
      }
   }

   private static float clampProgress(float var0) {
      return Float.isFinite(var0) ? Math.max(0.0F, Math.min(1.0F, var0)) : 0.0F;
   }

   public SoundifyConfig.PitchRange getPitchRange(String var1) {
      String var2 = storageKey(var1);
      SoundifyConfig.PitchRange var3 = this.pitches().get(var2);
      if (var3 == null && var1 != null && !var2.equals(var1)) {
         var3 = this.pitches().get(var1);
      }

      return var3 == null ? defaultPitchRange(var1) : sanitizePitchRange(var3.min, var3.max);
   }

   public void setSwingSoundCooldownMs(int var1) {
      this.swingSoundCooldownMs = clampSwingSoundCooldown(var1);
   }

   public void removeCustomSound(String var1) {
      this.customSounds().remove(var1);
      this.replacements().entrySet().removeIf(var1x -> var1.equals(var1x.getValue()));
      this.replacementSelections().replaceAll((var1x, var2) -> var2 == null ? List.of() : var2.stream().filter(var1xx -> !var1.equals(var1xx)).toList());
      this.replacementSelections().entrySet().removeIf(var1x -> {
         if (var1x.getValue().isEmpty()) {
            this.replacements().remove(var1x.getKey());
            return true;
         } else {
            this.replacements().put(var1x.getKey(), var1x.getValue().getFirst());
            return false;
         }
      });
      CustomSoundReplacements.invalidateReplacementCache();
   }

   private static float clampFade(float var0) {
      return Float.isFinite(var0) ? Math.max(0.0F, Math.min(5.0F, var0)) : 0.0F;
   }

   private static SoundifyConfig.PitchRange sanitizePitchRange(float var0, float var1) {
      float var2 = clampPitch(Float.isFinite(var0) ? var0 : 1.0F);
      float var3 = clampPitch(Float.isFinite(var1) ? var1 : var2);
      if (var3 < var2) {
         float var4 = var2;
         var2 = var3;
         var3 = var4;
      }

      return new SoundifyConfig.PitchRange(var2, var3);
   }

   public Map<String, String> replacementFolders() {
      LinkedHashMap var1 = new LinkedHashMap();

      for (Entry var3 : this.replacements().entrySet()) {
         String var4 = this.getReplacementFolder((String)var3.getKey());
         if (!var4.isBlank()) {
            var1.put((String)var3.getKey(), var4);
         }
      }

      return var1;
   }

   private static float sample(SoundifyConfig.PitchRange var0) {
      return samePitch(var0.min, var0.max) ? var0.min : var0.min + ThreadLocalRandom.current().nextFloat() * (var0.max - var0.min);
   }

   private SoundifyConfig.PitchRange configuredPitchRange(String var1) {
      String var2 = storageKey(var1);
      SoundifyConfig.PitchRange var3 = this.pitches().get(var2);
      if (var3 == null && var1 != null && !var2.equals(var1)) {
         var3 = this.pitches().get(var1);
      }

      return var3;
   }

   public void setUnderwaterPitchReduction(float var1) {
      this.underwaterPitchReduction = sanitizeUnderwaterPitchReduction(var1);
   }

   public Map<String, List<String>> replacementSources() {
      LinkedHashMap var1 = new LinkedHashMap();
      LinkedHashSet var2 = new LinkedHashSet<>(this.replacements().keySet());
      var2.addAll(this.replacementSelections().keySet());

      for (String var4 : var2) {
         List var5 = this.getReplacementSources(var4);
         if (!var5.isEmpty()) {
            var1.put(var4, var5);
         }
      }

      return var1;
   }

   public float mapCodePitch(String var1, float var2, float var3, float var4) {
      SoundifyConfig.PitchRange var5 = this.getPitchRange(var1);
      if (samePitch(var3, var4)) {
         return var5.min;
      }

      float var6 = (var2 - var3) / (var4 - var3);
      var6 = Math.max(0.0F, Math.min(1.0F, var6));
      return var5.min + var6 * (var5.max - var5.min);
   }

   public String getReplacementFolder(String var1) {
      String var2 = storageKey(var1);
      String var3 = this.replacements().getOrDefault(var2, this.replacements().getOrDefault(var1, ""));
      return var3.isBlank() ? "" : this.customSounds().getOrDefault(var3, var3);
   }

   public void setReplacementFolder(String var1, String var2) {
      if (var2 != null && !var2.isBlank()) {
         String var3 = this.addCustomSound(var2);
         this.setReplacementCustomSound(var1, var3);
      } else {
         this.clearReplacement(var1);
      }
   }

   public static void saveDebounced() {
      long var0 = ++pendingSaveVersion;
      SoundifyClientScheduler.schedule("soundify-config-save", 5, () -> {
         if (var0 == pendingSaveVersion) {
            save();
         }
      });
   }

   public int killstreakTimeoutSeconds() {
      return clampKillstreakTimeout(this.killstreakTimeoutSeconds);
   }

   public int swingSoundCooldownMs() {
      return clampSwingSoundCooldown(this.swingSoundCooldownMs);
   }

   public SoundifyConfig.AudioTrim getCustomSoundTrim(Path var1) {
      String var2 = normalizeFile(var1);
      if (var2.isBlank()) {
         return null;
      }

      SoundifyConfig.AudioTrim var3 = this.trims().get(var2);
      return var3 == null ? null : sanitizeTrim(var3.start, var3.end, var3.fadeIn, var3.fadeOut);
   }

   private Map<String, SoundifyConfig.AudioTrim> trims() {
      if (this.customSoundTrims == null) {
         this.customSoundTrims = new LinkedHashMap<>();
      }

      return this.customSoundTrims;
   }

   public void setActiveProfileName(String var1) {
      this.activeProfileName = var1 == null ? "" : var1;
   }

   private static SoundifyConfig.PitchRange defaultPitchRange(String var0) {
      SoundifyConfig.PitchRange var1 = SoundifyCodePitchDefaults.range(var0);
      if (var1 != null) {
         return sanitizePitchRange(var1.min, var1.max);
      }

      try {
         return sanitizePitchRange(CustomSounds.defaultMinPitch(var0), CustomSounds.defaultMaxPitch(var0));
      } catch (LinkageError | RuntimeException var3) {
         return new SoundifyConfig.PitchRange(1.0F, 1.0F);
      }
   }

   private static int clampUnderwaterBassReverbStrength(int var0) {
      return Math.max(0, Math.min(200, var0));
   }

   private static float defaultPitchCenter(String var0) {
      String var1 = var0;
      String var2 = "soundify-reborn:";
      if (var0 != null && var0.startsWith(var2)) {
         var1 = var0.substring(var2.length());
      }

      if (SoundEventRegistry.get(var1) == null) {
         return 1.0F;
      }

      try {
         return (CustomSounds.defaultMinPitch(var0) + CustomSounds.defaultMaxPitch(var0)) / 2.0F;
      } catch (LinkageError | RuntimeException var4) {
         return 1.0F;
      }
   }

   public boolean hasPitchOverride(String var1) {
      return this.configuredPitchRange(var1) != null;
   }

   public Map<String, String> customSoundFolders() {
      return this.customSounds();
   }

   private Map<String, Integer> volumes() {
      if (this.soundVolumes == null) {
         this.soundVolumes = new LinkedHashMap<>();
      }

      return this.soundVolumes;
   }

   private static String normalizeFolder(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            Path var1 = Path.of(var0).toAbsolutePath().normalize();
            String var2 = Files.exists(var1) ? var1.toRealPath().toString() : var1.toString();
            return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("windows") ? var2.toLowerCase(Locale.ROOT) : var2;
         } catch (InvalidPathException var3) {
            return var0.trim();
         } catch (IOException var4) {
            return Path.of(var0).toAbsolutePath().normalize().toString();
         }
      } else {
         return "";
      }
   }

   private static String normalizeFile(Path var0) {
      if (var0 == null) {
         return "";
      }

      try {
         Path var1 = var0.toAbsolutePath().normalize();
         if (Files.exists(var1)) {
            var1 = var1.toRealPath();
         }

         String var2 = var1.toString();
         return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("windows") ? var2.toLowerCase(Locale.ROOT) : var2;
      } catch (InvalidPathException | IOException var3) {
         return var0.toAbsolutePath().normalize().toString();
      }
   }

   public int wideReverbStrength() {
      return clampWideReverbStrength(this.wideReverbStrength);
   }

   public void setUnderwaterAudioEnabled(boolean var1) {
      this.underwaterAudioEnabled = var1;
   }

   private static String customSoundIdBase(String var0) {
      String var1 = var0;

      try {
         Path var2 = Path.of(var0).getFileName();
         if (var2 != null) {
            var1 = var2.toString();
         }
      } catch (InvalidPathException var3) {
      }

      String var4 = INVALID_CUSTOM_SOUND_ID_CHARS.matcher(var1.toLowerCase(Locale.ROOT).trim()).replaceAll("_");
      var4 = var4.replaceAll("_+", "_");
      var4 = var4.replaceAll("^_+|_+$", "");
      return var4.isBlank() ? "custom_sound" : var4;
   }

   private Map<String, String> customSounds() {
      if (this.customSoundFolders == null) {
         this.customSoundFolders = new LinkedHashMap<>();
      }

      return this.customSoundFolders;
   }

   public float samplePitch(String var1) {
      String var2 = storageKey(var1);
      SoundifyConfig.PitchRange var3 = this.pitches().get(var2);
      if (var3 == null && var1 != null && !var2.equals(var1)) {
         var3 = this.pitches().get(var1);
      }

      return sample(var3 == null ? defaultPitchRange(var1) : sanitizePitchRange(var3.min, var3.max));
   }

   private Map<String, SoundifyConfig.PitchRange> pitches() {
      if (this.soundPitches == null) {
         this.soundPitches = new LinkedHashMap<>();
      }

      return this.soundPitches;
   }

   public void setUnderwaterLowpassStrength(int var1) {
      this.underwaterLowpassStrength = clampUnderwaterLowpassStrength(var1);
   }

   public void setCustomSoundTrim(Path var1, float var2, float var3) {
      SoundifyConfig.AudioTrim var4 = this.getCustomSoundTrim(var1);
      this.setCustomSoundTrim(var1, var2, var3, var4 == null ? 0.0F : var4.fadeIn, var4 == null ? 0.0F : var4.fadeOut);
   }

   private Map<String, String> replacements() {
      if (this.soundReplacements == null) {
         this.soundReplacements = new LinkedHashMap<>();
      }

      return this.soundReplacements;
   }

   public void setFollowVanillaGuiScale(boolean var1) {
      this.followVanillaGuiScale = var1;
   }

   public float sampleCodePitch(String var1) {
      rejectDynamicCodePitch(var1);
      return sample(this.getPitchRange(var1));
   }

   public void setKillstreakTimeoutSeconds(int var1) {
      this.killstreakTimeoutSeconds = clampKillstreakTimeout(var1);
   }

   public void setWideReverbStrength(int var1) {
      this.wideReverbStrength = clampWideReverbStrength(var1);
   }

   private static int clampKillstreakTimeout(int var0) {
      return Math.max(10, Math.min(120, var0));
   }

   public void setCustomSoundTrim(Path var1, float var2, float var3, float var4, float var5) {
      String var6 = normalizeFile(var1);
      if (!var6.isBlank()) {
         SoundifyConfig.AudioTrim var7 = sanitizeTrim(var2, var3, var4, var5);
         if (var7.start <= 0.0F && var7.end >= 1.0F && var7.fadeIn <= 0.0F && var7.fadeOut <= 0.0F) {
            this.trims().remove(var6);
         } else {
            this.trims().put(var6, var7);
         }

         CustomSoundReplacements.invalidateReplacementCache();
      }
   }

   public String getActiveProfileName() {
      return this.activeProfileName == null ? "" : this.activeProfileName;
   }

   public String getReplacementEditorSoundId(String var1) {
      return this.replacementEditorSoundId != null && !this.replacementEditorSoundId.isBlank() ? this.replacementEditorSoundId : var1;
   }

   public void setReplacementCustomSound(String var1, String var2) {
      this.setReplacementCustomSounds(var1, var2 == null ? List.of() : List.of(var2));
   }

   public List<String> getReplacementCustomSoundIds(String var1) {
      String var2 = storageKey(var1);
      List var3 = this.replacementSelections().get(var2);
      if (var3 == null) {
         var3 = this.replacementSelections().get(var1);
      }

      if (var3 != null) {
         return var3.stream().filter(this.customSounds()::containsKey).distinct().toList();
      }

      String var4 = this.replacements().getOrDefault(var2, this.replacements().getOrDefault(var1, ""));
      return this.customSounds().containsKey(var4) ? List.of(var4) : List.of();
   }

   public void setGuiScale(int var1) {
      this.guiScale = Math.max(1, Math.min(4, var1));
   }

   public String addCustomSound(String var1) {
      String var2 = this.customSoundIdForFolder(var1);
      if (!var2.isBlank()) {
         return var2;
      }

      String var3 = this.uniqueCustomSoundId(var1);
      this.customSounds().put(var3, var1);
      CustomSoundReplacements.invalidateReplacementCache();
      return var3;
   }

   public void clearReplacement(String var1) {
      this.replacements().remove(storageKey(var1));
      this.replacements().remove(var1);
      this.replacementSelections().remove(storageKey(var1));
      this.replacementSelections().remove(var1);
      CustomSoundReplacements.invalidateReplacementCache();
   }

   private static float clampPitch(float var0) {
      return Math.max(0.0F, Math.min(2.0F, var0));
   }

   private static float sample(SoundifyConfig.PitchRange var0, class_5819 var1) {
      return samePitch(var0.min, var0.max) ? var0.min : var0.min + var1.method_43057() * (var0.max - var0.min);
   }

   public String getUiLanguage() {
      return normalizeUiLanguage(this.uiLanguage);
   }

   private String uniqueCustomSoundId(String var1) {
      String var2 = customSoundIdBase(var1);
      String var3 = var2;

      for (int var4 = 2; this.customSounds().containsKey(var3); var4++) {
         var3 = var2 + "_" + var4;
      }

      return var3;
   }

   private static int clampSwingSoundCooldown(int var0) {
      return Math.max(100, Math.min(500, var0));
   }

   private static SoundifyConfig.AudioTrim sanitizeTrim(float var0, float var1, float var2, float var3) {
      float var4 = clampProgress(var0);
      float var5 = clampProgress(var1);
      if (var5 < var4) {
         float var6 = var4;
         var4 = var5;
         var5 = var6;
      }

      return new SoundifyConfig.AudioTrim(var4, var5, clampFade(var2), clampFade(var3));
   }

   public int guiScale() {
      return Math.max(1, Math.min(4, this.guiScale));
   }

   public float applyPitchOverride(String var1, float var2) {
      return this.hasPitchOverride(var1) ? var2 * this.samplePitchMultiplier(var1) : var2;
   }

   private static String storageKey(String var0) {
      return storageKeyForInternalUse(var0);
   }

   public float underwaterPitchReduction() {
      return sanitizeUnderwaterPitchReduction(this.underwaterPitchReduction);
   }

   public float sampleCodePitch(String var1, Random var2) {
      rejectDynamicCodePitch(var1);
      SoundifyConfig.PitchRange var3 = this.getPitchRange(var1);
      return samePitch(var3.min, var3.max) ? var3.min : var3.min + var2.nextFloat() * (var3.max - var3.min);
   }

   public static final class AudioTrim {
      public float start;
      public float fadeIn;
      public float end = 1.0F;
      public float fadeOut;

      public AudioTrim(float var1, float var2) {
         this.start = var1;
         this.end = var2;
      }

      public AudioTrim() {
      }

      public AudioTrim(float var1, float var2, float var3, float var4) {
         this.start = var1;
         this.end = var2;
         this.fadeIn = var3;
         this.fadeOut = var4;
      }
   }

   public static final class PitchRange {
      public float min = 1.0F;
      public float max = 1.0F;

      public PitchRange() {
      }

      public PitchRange(float var1, float var2) {
         this.min = var1;
         this.max = var2;
      }
   }
}
