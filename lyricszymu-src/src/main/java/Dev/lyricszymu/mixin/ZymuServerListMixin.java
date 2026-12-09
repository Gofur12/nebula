package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ServerSelectionList.class})
public abstract class ZymuServerListMixin {
   @Inject(
      method = {"method_20131"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$filterServerEntries(CallbackInfo var1) {
      if (ZymuMenuRenderer.isThreePaneActive()) {
         ZymuMenuRenderer.filterServerEntries((ServerSelectionList)(Object)this);
      }
   }
}
