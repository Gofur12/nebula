package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.render.MenuSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Checkbox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skins vanilla option checkboxes without changing their state or input callbacks. */
@Mixin(Checkbox.class)
public abstract class CheckboxMixin {
    @Inject(method = "renderContents", at = @At("HEAD"), cancellable = true)
    private void nebula$renderCheckbox(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!NebulaConfig.get().menuSkin) return;
        var screen = Minecraft.getInstance().screen;
        if (screen == null || !MenuSkin.active(screen)) return;
        MenuSkin.drawCheckbox(g, (Checkbox) (Object) this, mouseX, mouseY);
        ci.cancel();
    }
}
