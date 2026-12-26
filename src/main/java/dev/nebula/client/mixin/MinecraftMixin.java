package dev.nebula.client.mixin;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.NebulaTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    /** Swaps Minecraft's title screen for the Nebula one (toggle: Settings > Minecraft Menus). */
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen nebula$replaceTitle(Screen screen) {
        if (screen != null && screen.getClass() == TitleScreen.class && NebulaConfig.get().nebulaTitle) {
            return new NebulaTitleScreen();
        }
        return screen;
    }

    @Inject(method = "setScreen", at = @At("HEAD"))
    private void nebula$beginJourney(Screen screen, CallbackInfo ci) {
        dev.nebula.client.journey.Journey.onLoadingScreen(screen);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void nebula$journeyTick(CallbackInfo ci) {
        dev.nebula.client.journey.Journey.tick();
    }
}
