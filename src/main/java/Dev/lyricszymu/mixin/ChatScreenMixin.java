package dev.nebula.client.mixin;

import Dev.lyricszymu.render.TopBar;
import net.minecraft.class_11909;
import net.minecraft.class_332;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_408.class)
public abstract class ChatScreenMixin {
   @Inject(method = "method_25394", at = @At("TAIL"), require = 0)
   private void lyricszymu$renderTopBarInChat(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      TopBar.renderInChat(var1, var2, var3);
   }

   @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true, require = 0)
   private void lyricszymu$clickTopBarInChat(class_11909 var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (var1 != null && var1.method_74245() == 0 && TopBar.handleChatClick(var1.comp_4798(), var1.comp_4799())) {
         var3.setReturnValue(true);
      }
   }
}
