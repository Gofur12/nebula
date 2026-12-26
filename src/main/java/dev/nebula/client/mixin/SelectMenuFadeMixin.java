package dev.nebula.client.mixin;

import dev.nebula.client.ui.menu.SelectMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Transisi memudar saat layar pilih dunia/server dibuka. */
@Mixin(Screen.class)
public abstract class SelectMenuFadeMixin {
    @Inject(method = "renderWithTooltipAndSubtitles", at = @At("TAIL"))
    private void nebula$fade(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (SelectMenu.applies(self)) SelectMenu.overlay(self, g);
    }
}
