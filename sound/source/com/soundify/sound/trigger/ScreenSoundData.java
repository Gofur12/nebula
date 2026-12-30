package com.soundify.sound.trigger;

import net.minecraft.class_3414;

public class ScreenSoundData {
   private final float volume;
   private final class_3414 sound;
   private final float pitch;

   public class_3414 getSound() {
      return this.sound;
   }

   public ScreenSoundData(class_3414 var1, float var2) {
      this(var1, var2, 1.0F);
   }

   public float getPitch() {
      return this.pitch;
   }

   public ScreenSoundData(class_3414 var1, float var2, float var3) {
      this.sound = var1;
      this.pitch = var2;
      this.volume = var3;
   }

   public ScreenSoundData(class_3414 var1) {
      this(var1, 1.0F, 1.0F);
   }

   public float getVolume() {
      return this.volume;
   }
}
