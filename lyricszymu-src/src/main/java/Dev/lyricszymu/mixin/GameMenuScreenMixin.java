package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.theme.ZymuVanillaThemeRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PauseScreen.class})
public abstract class GameMenuScreenMixin {
   @Shadow
   private boolean field_19319;

   @Inject(
      method = {"method_25420"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$renderPauseBackdrop(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.field_19319) {
         Screen var6 = (Screen)(Object)this;
         ZymuVanillaThemeRenderer.renderGameMenuBackdrop(var1, var6.width, var6.height);
      }
   }
}
