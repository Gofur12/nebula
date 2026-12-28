package dev.nebula.client.mixin;

import dev.nebula.client.journey.LeaveScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tombol keluar di menu jeda memutar robekan kosmik dulu. */
@Mixin(Button.class)
public abstract class JourneyLeaveMixin {
    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true, require = 0)
    private void nebula$leave(InputWithModifiers input, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof PauseScreen)) return;
        Button self = (Button) (Object) this;
        String label = self.getMessage().getString();
        if (!label.equals(Component.translatable("menu.returnToMenu").getString())
                && !label.equals(Component.translatable("menu.disconnect").getString())) return;
        if (LeaveScreen.intercept(mc, () -> self.onPress(input))) ci.cancel();
    }
}
