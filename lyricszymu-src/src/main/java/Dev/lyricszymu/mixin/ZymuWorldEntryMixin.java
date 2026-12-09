package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList.WorldListEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldListEntry.class})
public abstract class ZymuWorldEntryMixin {
   @Inject(
      method = {"method_25343"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$renderWorldEntry(GuiGraphics var1, int var2, int var3, boolean var4, float var5, CallbackInfo var6) {
      if (ZymuMenuRenderer.isThreePaneActive()) {
         ZymuMenuRenderer.renderWorldEntry(var1, (WorldListEntry)(Object)this, var2, var3, var4);
         var6.cancel();
      }
   }
}
