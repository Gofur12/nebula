package dev.nebula.client.mixin;

import dev.nebula.client.ai.NebulaWaypointHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class WaypointHudMixin {
    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void nebula$waypoints(GuiGraphics graphics, DeltaTracker tracker, CallbackInfo ci) {
        NebulaWaypointHud.render(graphics);
    }
}
