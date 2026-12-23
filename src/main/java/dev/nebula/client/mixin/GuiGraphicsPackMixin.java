package dev.nebula.client.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.nebula.client.ui.render.NebulaGuiPack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Redirects vanilla container background blits to the bundled animated strips. */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsPackMixin {
    @Inject(method = "blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V",
            at = @At("HEAD"), cancellable = true, require = 1)
    private void nebula$useBundledGui(RenderPipeline pipeline, Identifier texture, int x, int y,
                                      float u, float v, int width, int height,
                                      int textureWidth, int textureHeight, CallbackInfo ci) {
        NebulaGuiPack.Sheet sheet = NebulaGuiPack.replacement(texture);
        if (sheet == null) return;
        ci.cancel();
        // The replacement id is not in the table, so this call passes straight through.
        ((GuiGraphics) (Object) this).blit(pipeline, sheet.texture(), x, y, u, v + sheet.frameV(),
                width, height, sheet.width(), sheet.height() * NebulaGuiPack.FRAMES);
    }
}
