package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.OptionsList.Entry;
import net.minecraft.client.gui.components.OptionsList.HeaderEntry;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList.CategoryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entry.class, HeaderEntry.class, CategoryEntry.class})
public abstract class ZymuOptionEntryMixin {
   @Inject(
      method = {"method_25343"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$renderStyledOptionEntry(GuiGraphics var1, int var2, int var3, boolean var4, float var5, CallbackInfo var6) {
      if (ZymuMenuRenderer.shouldStyleCurrentScreen()) {
         ZymuMenuRenderer.renderStyledOptionEntry(var1, (net.minecraft.client.gui.components.AbstractSelectionList.Entry<?>)this, var2, var3, var5);
         var6.cancel();
      }
   }
}
