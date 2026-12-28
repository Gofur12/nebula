package com.soundify.sound.replacement;

import com.soundify.SoundifyReborn;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ReplacementFileCatalog {
   private static final int DECODABLE_CACHE_LIMIT = 4096;
   private final Map<ReplacementFileCatalog.SoundFileCacheKey, List<Path>> soundFileCache;
   public static final String SUPPORTED_SOUND_FILE_DESCRIPTION = ".ogg, .wav, or .mp3";
   private final Set<Path> warnedUnplayableSoundFiles;
   private static final int SOUND_FILE_CACHE_LIMIT = 512;
   private volatile long generation;
   private final Map<String, Boolean> decodableSoundFileCache = new ConcurrentHashMap<>();

   public synchronized void invalidate() {
      this.generation++;
      this.decodableSoundFileCache.clear();
      this.soundFileCache.clear();
      this.warnedUnplayableSoundFiles.clear();
   }

   public List<Path> filesForSources(List<String> var1) {
      ArrayList var2 = new ArrayList();

      for (String var4 : var1) {
         try {
            var2.addAll(this.files(Path.of(var4)));
         } catch (InvalidPathException var6) {
         }
      }

      return var2.stream().distinct().toList();
   }

   private boolean isVorbisOgg(Path var1) {
      byte[] var2 = new byte[8192];

      int var3;
      try (InputStream var4 = Files.newInputStream(var1)) {
         var3 = var4.read(var2);
      } catch (IOException var10) {
         return false;
      }

      if (var3 <= 0) {
         return false;
      }

      byte[] var11 = new byte[]{118, 111, 114, 98, 105, 115};

      for (int var5 = 0; var5 <= var3 - var11.length; var5++) {
         boolean var6 = true;

         for (int var7 = 0; var7 < var11.length; var7++) {
            if (var2[var5 + var7] != var11[var7]) {
               var6 = false;
               break;
            }
         }

         if (var6) {
            return true;
         }
      }

      return false;
   }

   private void appendFileFingerprint(MessageDigest var1, Path var2, String var3) throws IOException {
      String var4 = var3 + "|" + Files.size(var2) + "|" + Files.getLastModifiedTime(var2).toMillis() + "\n";
      var1.update(var4.getBytes(StandardCharsets.UTF_8));
   }

   private List<Path> listSupportedExtensionFiles(Path var1) throws IOException {
      if (var1 == null) {
         return List.of();
      }

      if (Files.isRegularFile(var1)) {
         return this.hasSupportedSoundExtension(var1) ? List.of(var1) : List.of();
      }

      if (!Files.isDirectory(var1)) {
         return List.of();
      }

      try (Stream var2 = Files.walk(var1)) {
         return var2.filter(var0 -> Files.isRegularFile(var0)).filter(this::hasSupportedSoundExtension).toList();
      }
   }

   public int soundFileCount(Path var1) {
      return this.files(var1).size();
   }

   private boolean isDecodableExternalAudioCached(Path var1) {
      String var2 = this.decodableCacheKey(var1);
      Boolean var3 = this.decodableSoundFileCache.get(var2);
      if (var3 != null) {
         return var3;
      }

      boolean var4 = this.isDecodableExternalAudio(var1);
      if (this.decodableSoundFileCache.size() >= 4096) {
         this.decodableSoundFileCache.clear();
      }

      this.decodableSoundFileCache.put(var2, var4);
      return var4;
   }

   public List<Path> files(Path var1) {
      if (var1 == null) {
         return List.of();
      }

      Path var2 = var1.toAbsolutePath().normalize();
      ReplacementFileCatalog.SoundFileSnapshot var3 = this.soundFileSnapshot(var2);
      if (var3 == null) {
         return List.of();
      }

      ReplacementFileCatalog.SoundFileCacheKey var4 = new ReplacementFileCatalog.SoundFileCacheKey(var2.toString(), this.generation, var3.fingerprint());
      List var5 = this.soundFileCache.get(var4);
      if (var5 != null) {
         return var5;
      }

      synchronized (this.soundFileCache) {
         var5 = this.soundFileCache.get(var4);
         if (var5 != null) {
            return var5;
         }

         var5 = var3.files().stream().filter(this::isSupportedSoundFile).toList();
         trimCache(this.soundFileCache, 512);
         this.soundFileCache.put(var4, var5);
         return var5;
      }
   }

   public String supportedSoundFileDescription() {
      return ".ogg, .wav, or .mp3";
   }

   public int supportedExtensionFileCount(Path var1) {
      try {
         return this.listSupportedExtensionFiles(var1).size();
      } catch (IOException var3) {
         return 0;
      }
   }

   private boolean isDecodableExternalAudio(Path var1) {
      FileAudioStream var2 = null;

      try {
         var2 = new FileAudioStream(var1);
         ByteBuffer var3 = var2.method_19720(4096);
         return var3 != null && var3.remaining() > 0;
      } catch (IOException | RuntimeException var15) {
         Path var4 = var1.toAbsolutePath().normalize();
         if (this.warnedUnplayableSoundFiles.add(var4)) {
            SoundifyReborn.LOGGER.warn("Skipping unsupported custom sound file '{}': {}", var4, var15.getMessage());
         }

         return false;
      } finally {
         if (var2 != null) {
            try {
               var2.close();
            } catch (IOException var14) {
            }
         }
      }
   }

   public Map<String, List<Path>> resolve(Map<String, List<String>> var1, Predicate<String> var2) {
      LinkedHashMap var3 = new LinkedHashMap();

      for (Entry var5 : var1.entrySet()) {
         if (var2.test((String)var5.getKey())) {
            List var6 = this.filesForSources((List<String>)var5.getValue());
            if (!var6.isEmpty()) {
               var3.put((String)var5.getKey(), var6);
            }
         }
      }

      return var3;
   }

   public boolean hasSoundFiles(Path var1) {
      return var1 != null && !this.files(var1).isEmpty();
   }

   private String hexDigest(byte[] var1) {
      StringBuilder var2 = new StringBuilder(var1.length * 2);

      for (byte var6 : var1) {
         var2.append(String.format(Locale.ROOT, "%02x", var6));
      }

      return var2.toString();
   }

   private static <K, V> void trimCache(Map<K, V> var0, int var1) {
      while (var0.size() >= var1) {
         Object var2 = var0.keySet().stream().findFirst().orElse(null);
         if (var2 == null) {
            return;
         }

         var0.remove(var2);
      }
   }

   private ReplacementFileCatalog.SoundFileSnapshot soundFileSnapshot(Path var1) {
      try {
         MessageDigest var2 = MessageDigest.getInstance("SHA-256");
         if (Files.isRegularFile(var1)) {
            this.appendFileFingerprint(var2, var1, var1.getFileName().toString());
            return new ReplacementFileCatalog.SoundFileSnapshot(this.hexDigest(var2.digest()), List.of(var1));
         }

         if (!Files.isDirectory(var1)) {
            return new ReplacementFileCatalog.SoundFileSnapshot("missing", List.of());
         }

         List var3;
         try (Stream var4 = Files.walk(var1)) {
            var3 = var4.filter(var0 -> Files.isRegularFile(var0))
               .sorted(Comparator.comparing(var1x -> var1.relativize(var1x).toString().toLowerCase(Locale.ROOT)))
               .toList();

            for (Path var6 : var3) {
               this.appendFileFingerprint(var2, var6, var1.relativize(var6).toString());
            }
         }

         return new ReplacementFileCatalog.SoundFileSnapshot(this.hexDigest(var2.digest()), var3);
      } catch (IOException | NoSuchAlgorithmException var9) {
         return null;
      }
   }

   private boolean isSupportedSoundFile(Path var1) {
      String var2 = var1.getFileName().toString().toLowerCase(Locale.ROOT);
      if (var2.endsWith(".ogg")) {
         return this.isVorbisOgg(var1);
      } else {
         return !var2.endsWith(".wav") && !var2.endsWith(".mp3") ? false : this.isDecodableExternalAudioCached(var1);
      }
   }

   private boolean hasSupportedSoundExtension(Path var1) {
      String var2 = var1.getFileName().toString().toLowerCase(Locale.ROOT);
      return var2.endsWith(".ogg") || var2.endsWith(".wav") || var2.endsWith(".mp3");
   }

   public ReplacementFileCatalog() {
      this.soundFileCache = new ConcurrentHashMap<>();
      this.warnedUnplayableSoundFiles = ConcurrentHashMap.newKeySet();
   }

   private String decodableCacheKey(Path var1) {
      Path var2 = var1.toAbsolutePath().normalize();

      try {
         return var2 + "|" + Files.size(var2) + "|" + Files.getLastModifiedTime(var2).toMillis();
      } catch (IOException var4) {
         return var2.toString();
      }
   }

   private record SoundFileCacheKey(String folder, long generation, String fingerprint) {
   }

   private record SoundFileSnapshot(String fingerprint, List<Path> files) {
   }
}
