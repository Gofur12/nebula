package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.theme.ZymuVanillaThemeRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AbstractButton.class})
public abstract class PressableWidgetMixin {
   @Inject(
      method = {"method_75794"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$drawZymuButton(GuiGraphics var1, CallbackInfo var2) {
      AbstractWidget var3 = (AbstractWidget)(Object)this;
      if (ZymuVanillaThemeRenderer.shouldStyleWidget(var3)) {
         ZymuVanillaThemeRenderer.drawButton(var1, var3);
         var2.cancel();
      }
   }
}
