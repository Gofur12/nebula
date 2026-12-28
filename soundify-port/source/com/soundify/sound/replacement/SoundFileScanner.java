package com.soundify.sound.replacement;

import java.nio.file.Path;
import java.util.List;

public final class SoundFileScanner {
   public static String supportedExtensionDescription() {
      return CustomSoundReplacements.supportedSoundFileDescription();
   }

   public static boolean hasFiles(Path var0) {
      return CustomSoundReplacements.hasSoundFiles(var0);
   }

   public static List<Path> files(Path var0) {
      return CustomSoundReplacements.soundFiles(var0);
   }

   public static int supportedExtensionCount(Path var0) {
      return CustomSoundReplacements.supportedExtensionFileCount(var0);
   }

   public static int count(Path var0) {
      return CustomSoundReplacements.soundFileCount(var0);
   }

   private SoundFileScanner() {
   }
}
