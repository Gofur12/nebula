package dev.nebulamusicmusic.mixin;

import dev.nebulamusicmusic.render.ChatBubble3dInteraction;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_310.class)
public abstract class StreamClientMixin {
   @Inject(method = "method_1536", at = @At("HEAD"), cancellable = true, require = 0)
   private void nebula$clickBubble(CallbackInfoReturnable<Boolean> cir) {
      if (ChatBubble3dInteraction.onDoAttack((class_310)(Object)this)) {
         cir.setReturnValue(Boolean.FALSE);
      }
   }

   @Inject(method = "method_1590", at = @At("HEAD"), cancellable = true, require = 0)
   private void nebula$holdBubble(boolean breaking, CallbackInfo ci) {
      if (ChatBubble3dInteraction.onHandleBlockBreaking((class_310)(Object)this, breaking)) {
         ci.cancel();
      }
   }
}
