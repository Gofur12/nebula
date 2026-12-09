package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.OnlineServerEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({OnlineServerEntry.class})
public abstract class ZymuServerEntryMixin {
   @Inject(
      method = {"method_25343"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$renderServerEntry(GuiGraphics var1, int var2, int var3, boolean var4, float var5, CallbackInfo var6) {
      if (ZymuMenuRenderer.isThreePaneActive()) {
         ZymuMenuRenderer.renderServerEntry(var1, (OnlineServerEntry)(Object)this, var2, var3, var4);
         var6.cancel();
      }
   }
}
