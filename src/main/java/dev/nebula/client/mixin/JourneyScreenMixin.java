package dev.nebula.client.mixin;

import dev.nebula.client.journey.JourneyView;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Layar loading bawaan (termasuk "Saving world") diganti adegan astronot. */
@Mixin({LevelLoadingScreen.class, GenericMessageScreen.class, ConnectScreen.class,
        net.minecraft.client.gui.screens.ProgressScreen.class})
public abstract class JourneyScreenMixin {
    // ConnectScreen tidak punya renderBackground sendiri; latarnya ditangani ScreenMixin
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void nebula$journeyBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!JourneyView.replacesLoading()) return;
        Screen self = (Screen) (Object) this;
        JourneyView.draw(g, self.width, self.height);
        ci.cancel();
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void nebula$journeyContent(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (JourneyView.hidesContent()) ci.cancel();
    }
}
