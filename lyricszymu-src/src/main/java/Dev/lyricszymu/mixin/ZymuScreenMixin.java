package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import Dev.lyricszymu.gui.ZymuTitleScreenRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Screen.class})
public abstract class ZymuScreenMixin {
   @Inject(
      method = {"method_25426"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$onScreenInit(CallbackInfo var1) {
      ZymuMenuRenderer.onScreenInit((Screen)(Object)this);
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$onScreenMouseClicked(MouseButtonEvent var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      Screen var4 = (Screen)(Object)this;
      if (var4 instanceof TitleScreen && var1 != null && ZymuTitleScreenRenderer.handleMouseClicked((TitleScreen)var4, var1.x(), var1.y(), var1.button(), var1)
         )
       {
         var3.setReturnValue(true);
      }
   }

   @Inject(
      method = {"method_41843"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$onScreenClearAndInit(CallbackInfo var1) {
      ZymuMenuRenderer.onScreenInit((Screen)(Object)this);
   }

   @Inject(
      method = {"method_48640"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$onScreenRefreshPositions(CallbackInfo var1) {
      ZymuMenuRenderer.onScreenInit((Screen)(Object)this);
   }

   @Inject(
      method = {"method_25420"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$renderZymuScreenBg(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      Screen var6 = (Screen)(Object)this;
      if (ZymuMenuRenderer.onVanillaRenderBackgroundHead(var6, var1, var2, var3, var4)) {
         var5.cancel();
      }
   }

   @Inject(
      method = {"method_25420"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$renderZymuPanesOnPanorama(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      ZymuMenuRenderer.onVanillaRenderBackgroundTail((Screen)(Object)this, var1, var2, var3, var4);
   }

   @Inject(
      method = {"method_47413"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$renderZymuTooltipFallback(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      ZymuMenuRenderer.onVanillaRenderWithTooltipTail((Screen)(Object)this, var1, var2, var3, var4);
   }
}
