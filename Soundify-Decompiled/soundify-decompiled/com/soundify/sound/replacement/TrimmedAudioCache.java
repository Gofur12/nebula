package com.soundify.sound.replacement;

import java.nio.file.Path;

public final class TrimmedAudioCache {
   public static Path materialize(Path var0, float var1, float var2, float var3, float var4) {
      return CustomSoundReplacements.materializeTrimmedAudio(var0, var1, var2, var3, var4);
   }

   private TrimmedAudioCache() {
   }

   public static Path preview(Path var0, float var1, float var2, float var3, float var4) {
      return CustomSoundReplacements.createTrimmedPreview(var0, var1, var2, var3, var4);
   }
}
