package dev.nebula.client.mixin;

import Dev.lyricszymu.render.HotbarStyle;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.class_2960;
import net.minecraft.class_329;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_329.class)
public abstract class GuiHotbarMixin {
   @WrapOperation(
      method = "method_1759",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V")
   )
   private void lyricszymu$hotbar(class_332 g, RenderPipeline pipeline, class_2960 id, int x, int y, int w, int h, Operation<Void> original) {
      if (!HotbarStyle.draw(g, id, x, y, w, h)) {
         original.call(new Object[]{g, pipeline, id, x, y, w, h});
      }
   }
}
