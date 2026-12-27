package dev.nebula.client.mixin;

import dev.nebula.client.ui.render.MenuBackdrop;
import dev.nebula.client.ui.render.MenuSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    /**
     * GenericMessageScreen ("Preparing resources", "Saving world") tidak punya render sendiri,
     * jadi teksnya hanya bisa dicegah di sini.
     */
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void nebula$hideLoadingText(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Object self = this;
        if ((self instanceof net.minecraft.client.gui.screens.GenericMessageScreen
                || self instanceof net.minecraft.client.gui.screens.ProgressScreen)
                && dev.nebula.client.journey.JourneyView.hidesContent()) {
            ci.cancel();
        }
    }

    /** Replaces the dirt / panorama / blur background of Minecraft menus with the Nebula backdrop. */
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void nebula$background(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if ((self instanceof net.minecraft.client.gui.screens.ConnectScreen
                || self instanceof net.minecraft.client.gui.screens.ProgressScreen)
                && dev.nebula.client.journey.JourneyView.replacesLoading()) {
            dev.nebula.client.journey.JourneyView.draw(g, self.width, self.height);
            ci.cancel();
            return;
        }
        if (dev.nebula.client.ui.menu.SelectMenu.applies(self)) {
            dev.nebula.client.ui.menu.SelectMenu.draw(self, g);
            ci.cancel();
            return;
        }
        if (!MenuSkin.active(self) || dev.nebula.client.ui.render.WorldGui.wanted()) return;
        MenuBackdrop.draw(g, self.width, self.height, System.currentTimeMillis(), Minecraft.getInstance().level != null);
        ci.cancel();
    }
}
