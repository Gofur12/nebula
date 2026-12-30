package com.soundify.feature.item.elytra;

import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import net.minecraft.class_746;

public final class ElytraFlightSoundHandler {
   private static final SoundPitch ELYTRA_OPEN_PITCH = new SoundPitch("elytra_use");

   private ElytraFlightSoundHandler() {
   }

   public static void onFallFlyingStarted(class_746 var0) {
      if (var0 != null && var0.method_73183() != null) {
         float var1 = ELYTRA_OPEN_PITCH.next(var0.method_73183().method_8409());
         SoundPlayback.playOnPlayerConfigured(var0, SoundTriggers.get("elytra_use"), 0.9F, var1);
      }
   }
}
