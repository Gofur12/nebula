package dev.nebula.client.mixin;

import dev.nebula.client.journey.Journey;
import dev.nebula.client.journey.JourneyView;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Setelah layar loading tertutup, sisa perjalanan dan cinematic digambar menggantikan HUD. */
@Mixin(Gui.class)
public abstract class JourneyHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void nebula$journeyHud(GuiGraphics g, DeltaTracker tracker, CallbackInfo ci) {
        if (dev.nebula.client.journey.LeaveScreen.active()) {
            ci.cancel();
            return;
        }
        if (!Journey.running()) return;
        if (Minecraft.getInstance().screen == null) JourneyView.draw(g, g.guiWidth(), g.guiHeight());
        ci.cancel();
    }
}
