package Dev.lyricszymu.mixin;

import Dev.lyricszymu.render.ScreenshotHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({KeyboardHandler.class})
public abstract class KeyboardHandlerMixin {
   @WrapOperation(
      method = {"method_1466"},
      require = 0,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_318;method_1659(Ljava/io/File;Lnet/minecraft/class_276;Ljava/util/function/Consumer;)V"
      )}
   )
   private void lyricszymu$delayScreenshot(File dir, RenderTarget target, Consumer<Component> done, Operation<Void> original) {
      if (!ScreenshotHelper.defer(() -> original.call(new Object[]{dir, target, done}))) {
         original.call(new Object[]{dir, target, done});
      }
   }
}
