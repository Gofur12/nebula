package com.soundify.mixin.client.gui;

import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import com.soundify.util.GuiScreenAdapter;
import net.minecraft.class_310;
import net.minecraft.class_418;
import net.minecraft.class_437;
import net.minecraft.class_746;
import net.minecraft.class_418.class_8183;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_746.class)
public class DeathScreenRespawnSoundMixin {
   @Inject(method = "method_7331", at = @At("HEAD"))
   private void soundify$playReviveOnDeathScreenRespawn(CallbackInfo var1) {
      class_310 var2 = class_310.method_1551();
      class_437 var3 = GuiScreenAdapter.getScreen(var2.field_1705);
      if (this.soundify$isDeathScreenRespawn(var3)) {
         this.soundify$playReviveSound(var2);
      }
   }

   @Unique
   private void soundify$playReviveSound(class_310 var1) {
      SoundPlayback.playUi(SoundTriggers.get("death_screen_respawn"), 1.0F, 1.0F);
   }

   @Unique
   private boolean soundify$isDeathScreenRespawn(class_437 var1) {
      return var1 instanceof class_418 || var1 instanceof class_8183;
   }
}
