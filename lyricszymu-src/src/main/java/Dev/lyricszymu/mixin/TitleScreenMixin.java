package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuTitleScreenRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({TitleScreen.class})
public abstract class TitleScreenMixin {
   @Inject(
      method = {"method_25426"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$onTitleInit(CallbackInfo var1) {
      ZymuTitleScreenRenderer.onInit((TitleScreen)(Object)this);
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$onTitleMouseClicked(MouseButtonEvent var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (var1 != null && ZymuTitleScreenRenderer.handleMouseClicked((TitleScreen)(Object)this, var1.x(), var1.y(), var1.button(), var1)) {
         var3.setReturnValue(true);
      }
   }

   @Inject(
      method = {"method_25420"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$renderZymuBackground(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (ZymuTitleScreenRenderer.isZymuBackgroundActive()) {
         ZymuTitleScreenRenderer.renderZymuBackground((TitleScreen)(Object)this, var1);
         var5.cancel();
      }
   }

   @Inject(
      method = {"method_25394"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$renderTitleDashboard(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (ZymuTitleScreenRenderer.isZymuBackgroundActive()) {
         ZymuTitleScreenRenderer.renderFullDashboard((TitleScreen)(Object)this, var1, var2, var3, var4);
         var5.cancel();
      }
   }

   @Inject(
      method = {"method_25394"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$renderPanoramaOverlay(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (!ZymuTitleScreenRenderer.isZymuBackgroundActive()) {
         ZymuTitleScreenRenderer.renderPanoramaOverlay((TitleScreen)(Object)this, var1, var2, var3, var4);
      }
   }
}
