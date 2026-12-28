package com.soundify.mixin.client.gui;

import com.soundify.feature.gui.CreativeTabSoundState;
import com.soundify.sound.SoundPlayback;
import com.soundify.util.GuiScreenAdapter;
import net.minecraft.class_11910;
import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_481;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_312.class)
public class CreativeTabMouseReleaseSoundMixin {
   @Inject(method = "method_1601", at = @At("RETURN"))
   private void soundify$playCreativeTabSoundOnRelease(long var1, class_11910 var3, int var4, CallbackInfo var5) {
      if (var4 == 0) {
         boolean var6 = CreativeTabSoundState.isMouseDownInCreative();
         boolean var7 = CreativeTabSoundState.consumePendingReleaseSound();
         CreativeTabSoundState.clearMouseDown();
         if (var6 && var7) {
            if (GuiScreenAdapter.getScreen(class_310.method_1551().field_1705) instanceof class_481) {
               SoundPlayback.playUiConfigured("tab_click", SoundPlayback.applyConfiguredPitch("tab_click", 1.0F), 0.6F);
            }
         }
      }
   }

   @Inject(method = "method_1601", at = @At("HEAD"))
   private void soundify$captureCreativeMousePress(long var1, class_11910 var3, int var4, CallbackInfo var5) {
      if (var4 == 1) {
         CreativeTabSoundState.setMouseDownInCreative(GuiScreenAdapter.getScreen(class_310.method_1551().field_1705) instanceof class_481);
      }
   }
}
