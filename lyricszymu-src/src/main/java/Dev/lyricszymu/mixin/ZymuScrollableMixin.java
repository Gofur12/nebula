package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractScrollArea.class})
public abstract class ZymuScrollableMixin {
   @Inject(
      method = {"method_65507"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$getScrollbarX(CallbackInfoReturnable<Integer> var1) {
      if ((Object)this instanceof AbstractSelectionList var2 && ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledScrollbarX(var2));
      }
   }
}
