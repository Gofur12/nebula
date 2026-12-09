package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.theme.ZymuVanillaThemeRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AbstractSliderButton.class})
public abstract class SliderWidgetMixin {
   @Shadow
   protected double field_22753;

   @Inject(
      method = {"method_48579"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$renderZymuSlider(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      AbstractWidget var6 = (AbstractWidget)(Object)this;
      if (ZymuVanillaThemeRenderer.shouldStyleWidget(var6)) {
         if (ZymuVanillaThemeRenderer.renderSlider(var1, var6, this.field_22753)) {
            var5.cancel();
         }
      }
   }
}
