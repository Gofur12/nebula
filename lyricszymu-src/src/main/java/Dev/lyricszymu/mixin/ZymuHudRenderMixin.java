package Dev.lyricszymu.mixin;

import Dev.lyricszymu.render.ExtraHud;
import Dev.lyricszymu.render.Hud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Gui.class})
public abstract class ZymuHudRenderMixin {
   @Inject(
      method = {"method_1753"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$renderHudLayers(GuiGraphics var1, DeltaTracker var2, CallbackInfo var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4 != null && (var4.options == null || !var4.options.hideGui)) {
         Hud.renderWorldLayer(var1, var2);
         Hud.renderTopLayer(var1, var2);
         ExtraHud.render(var1, var2);
      }
   }
}
