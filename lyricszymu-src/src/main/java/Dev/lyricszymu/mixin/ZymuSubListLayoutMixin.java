package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen.LanguageSelectionList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({WorldSelectionList.class, ServerSelectionList.class, OptionsList.class, KeyBindsList.class, TransferableSelectionList.class, LanguageSelectionList.class})
public abstract class ZymuSubListLayoutMixin {
   @Inject(
      method = {"method_25322"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$subListRowWidth(CallbackInfoReturnable<Integer> var1) {
      AbstractSelectionList var2 = (AbstractSelectionList)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledRowWidth(var2));
      }
   }

   @Inject(
      method = {"method_25342"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$subListRowLeft(CallbackInfoReturnable<Integer> var1) {
      AbstractSelectionList var2 = (AbstractSelectionList)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledRowLeft(var2));
      }
   }

   @Inject(
      method = {"method_65507"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$subListScrollbarX(CallbackInfoReturnable<Integer> var1) {
      AbstractSelectionList var2 = (AbstractSelectionList)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledScrollbarX(var2));
      }
   }
}
