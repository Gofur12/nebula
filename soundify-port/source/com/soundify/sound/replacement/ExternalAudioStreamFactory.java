package com.soundify.sound.replacement;

import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.class_2960;
import net.minecraft.class_4234;

public final class ExternalAudioStreamFactory {
   public static boolean hasSource(class_2960 var0) {
      return CustomSoundReplacements.hasExternalStream(var0);
   }

   private ExternalAudioStreamFactory() {
   }

   public static Path sourcePath(class_2960 var0) {
      return CustomSoundReplacements.externalStreamPath(var0);
   }

   public static boolean shouldStream(class_2960 var0) {
      return CustomSoundReplacements.shouldStream(var0);
   }

   public static class_4234 open(class_2960 var0, boolean var1) throws IOException {
      return CustomSoundReplacements.openExternalStream(var0, var1);
   }
}
