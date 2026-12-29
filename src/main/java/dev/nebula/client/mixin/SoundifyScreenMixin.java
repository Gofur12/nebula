package dev.nebula.client.mixin;

import com.soundify.sound.SoundifyPlayback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Soundify's inventory and chat open/close cues, limited to in-world transitions. */
@Mixin(Minecraft.class)
public abstract class SoundifyScreenMixin {
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void soundify$screenChanged(Screen next, CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        if (client.level == null) return;
        Screen previous = client.screen;
        if (previous == next) return;
        if (previous instanceof ChatScreen && !(next instanceof ChatScreen))
            SoundifyPlayback.ui("chatclose", 1.0F, 1.0F);
        if (next instanceof ChatScreen && !(previous instanceof ChatScreen))
            SoundifyPlayback.ui("chatopen", 1.0F, 1.0F);
        if (previous instanceof InventoryScreen && !(next instanceof InventoryScreen))
            SoundifyPlayback.inventory("inventory_close", 1.0F, 1.0F);
        if (next instanceof InventoryScreen && !(previous instanceof InventoryScreen))
            SoundifyPlayback.inventory("inventory_open", 1.0F, 1.0F);
    }
}
