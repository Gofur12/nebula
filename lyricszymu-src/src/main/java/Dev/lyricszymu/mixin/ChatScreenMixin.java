package Dev.lyricszymu.mixin;

import Dev.lyricszymu.render.TopBar;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ChatScreen.class})
public abstract class ChatScreenMixin {
   @Inject(
      method = {"method_25394"},
      at = {@At("TAIL")},
      require = 0
   )
   private void lyricszymu$renderTopBarInChat(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      TopBar.renderInChat(var1, var2, var3);
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void lyricszymu$clickTopBarInChat(MouseButtonEvent var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (var1 != null && var1.button() == 0 && TopBar.handleChatClick(var1.x(), var1.y())) {
         var3.setReturnValue(true);
      }
   }
}
