package dev.nebulamusicmusic.mixin;

import dev.nebulamusicmusic.render.StreamHudRenderer;
import net.minecraft.class_11909;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_408.class)
public abstract class StreamChatScreenMixin {
   /** Klik baris live chat saat layar chat terbuka = pin / unpin. */
   @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true, require = 0)
   private void nebula$pinStreamChat(class_11909 click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
      if (click != null && click.method_74245() == 0) {
         long row = StreamHudRenderer.hitTestChatRow2D(click.comp_4798(), click.comp_4799());
         if (row > 0L) {
            StreamHudRenderer.togglePinChatRow2D(row);
            cir.setReturnValue(Boolean.TRUE);
         }
      }
   }
}
