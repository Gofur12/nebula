package dev.nebula.client.mixin;

import dev.nebula.client.ui.render.MenuSkin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
    /** Draws plain Minecraft buttons in the Nebula glass style. */
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void nebula$render(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        AbstractWidget w = (AbstractWidget) (Object) this;
        if (!MenuSkin.skinButton(w)) return;
        if (w.visible) MenuSkin.drawButton(g, w, mouseX, mouseY);
        ci.cancel();
    }
}
