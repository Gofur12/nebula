package com.soundify.feature.gui;

import net.minecraft.class_10799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_4185.class_4241;

public final class SoundifyMenuButton extends class_4185 {
   private static final int LOGO_TEXTURE_SIZE = 300;
   private static final class_2960 LOGO_TEXTURE = class_2960.method_60655("soundify-reborn", "textures/gui/logo_rounded.png");
   private static final int ICON_SIZE = 14;

   public SoundifyMenuButton(int var1, int var2, class_4241 var3) {
      super(var1, var2, 20, 20, class_2561.method_43470("Soundify Config"), var3, field_40754);
   }

   private int fadeTint() {
      int var1 = Math.max(0, Math.min(255, Math.round(255.0F * this.method_75798())));
      return var1 << 24 | 16777215;
   }

   protected void extractContents(class_332 var1, int var2, int var3, float var4) {
      this.extractDefaultSprite(var1);
      int var5 = this.method_46426() + (this.method_25368() - 14) / 2;
      int var6 = this.method_46427() + (this.method_25364() - 14) / 2;
      var1.method_25293(class_10799.field_56883, LOGO_TEXTURE, var5, var6, 0.0F, 0.0F, 14, 14, 300, 300, 300, 300, this.fadeTint());
   }
}
