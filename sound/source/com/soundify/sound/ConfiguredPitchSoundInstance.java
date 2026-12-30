package com.soundify.sound;

import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_5819;
import net.minecraft.class_1113.class_1114;

public final class ConfiguredPitchSoundInstance extends class_1109 implements ConfiguredPitchSound {
   public static ConfiguredPitchSoundInstance forConfiguredUi(class_3414 var0, float var1, float var2) {
      return new ConfiguredPitchSoundInstance(var0, var1, var2);
   }

   private ConfiguredPitchSoundInstance(class_3414 var1, float var2, float var3) {
      super(var1.comp_3319(), class_3419.field_61058, var3, var2, class_1113.method_43221(), false, 0, class_1114.field_5478, 0.0, 0.0, 0.0, true);
   }

   public ConfiguredPitchSoundInstance(class_3414 var1, class_3419 var2, float var3, float var4, class_5819 var5, double var6, double var8, double var10) {
      super(var1, var2, var3, var4, var5, var6, var8, var10);
   }
}
