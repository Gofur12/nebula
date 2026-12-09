package Dev.lyricszymu.mixin;

import Dev.lyricszymu.gui.ZymuMenuRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.NetworkServerEntry;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.OnlineServerEntry;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList.WorldListEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractSelectionList.class})
public abstract class ZymuEntryListMixin {
   @Inject(
      method = {"method_57715"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$cancelListBackground(GuiGraphics var1, CallbackInfo var2) {
      if (ZymuMenuRenderer.shouldStyleList((AbstractSelectionList<?>)(Object)this)) {
         var2.cancel();
      }
   }

   @Inject(
      method = {"method_57713"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$cancelListSeparators(GuiGraphics var1, CallbackInfo var2) {
      if (ZymuMenuRenderer.shouldStyleList((AbstractSelectionList<?>)(Object)this)) {
         var2.cancel();
      }
   }

   @Inject(
      method = {"method_44398"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$drawSelectionHighlight(GuiGraphics var1, @Coerce Object var2, int var3, CallbackInfo var4) {
      AbstractSelectionList var5 = (AbstractSelectionList)(Object)this;
      if (ZymuMenuRenderer.shouldStyleList(var5)) {
         ZymuMenuRenderer.drawEntrySelection(var1, var5, var2);
         var4.cancel();
      }
   }

   @Inject(
      method = {"method_44397"},
      at = {@At("HEAD")},
      require = 0
   )
   private void lyricszymu$prepareEntryRender(GuiGraphics var1, int var2, int var3, float var4, @Coerce Object var5, CallbackInfo var6) {
      AbstractSelectionList var7 = (AbstractSelectionList)(Object)this;
      if (ZymuMenuRenderer.shouldStyleList(var7)
         && !(var5 instanceof WorldListEntry)
         && !(var5 instanceof OnlineServerEntry)
         && !(var5 instanceof NetworkServerEntry)) {
         ZymuMenuRenderer.prepareAndDrawOptionEntry(var1, var7, var5, var2, var3);
      }
   }

   @Inject(
      method = {"method_25322"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$getRowWidth(CallbackInfoReturnable<Integer> var1) {
      AbstractSelectionList var2 = (AbstractSelectionList)(Object)this;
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
   private void lyricszymu$getRowLeft(CallbackInfoReturnable<Integer> var1) {
      AbstractSelectionList var2 = (AbstractSelectionList)(Object)this;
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
   private void lyricszymu$getScrollbarX(CallbackInfoReturnable<Integer> var1) {
      AbstractSelectionList var2 = (AbstractSelectionList)(Object)this;
      if (ZymuMenuRenderer.shouldStyleList(var2)) {
         var1.setReturnValue(ZymuMenuRenderer.getStyledScrollbarX(var2));
      }
   }
}
