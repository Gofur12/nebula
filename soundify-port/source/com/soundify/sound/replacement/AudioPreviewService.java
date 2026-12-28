package com.soundify.sound.replacement;

import java.nio.file.Path;

public final class AudioPreviewService {
   public static CustomSoundReplacements.AudioWaveform waveform(Path var0, int var1) {
      return CustomSoundReplacements.waveform(var0, var1);
   }

   public static CustomSoundReplacements.AudioPreview createPlayheadPreview(Path var0, float var1, float var2, float var3, float var4, float var5) {
      return CustomSoundReplacements.createPlayheadPreview(var0, var1, var2, var3, var4, var5);
   }

   public static void releaseStreams() {
      CustomSoundReplacements.releasePreviewStreams();
   }

   private AudioPreviewService() {
   }
}
