package dev.nebula.client.mixin;

import dev.nebula.client.ui.menu.SelectMenu;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Selama menata widget, lebar layar dipersempit sehingga seluruh menu pindah ke kiri. */
@Mixin({SelectWorldScreen.class, JoinMultiplayerScreen.class})
public abstract class SelectMenuLayoutMixin extends Screen {
    @Unique private int nebula$fullWidth;

    protected SelectMenuLayoutMixin(Component title) {
        super(title);
    }

    @Inject(method = "repositionElements", at = @At("HEAD"))
    private void nebula$narrow(CallbackInfo ci) {
        this.nebula$fullWidth = this.width;
        this.width = SelectMenu.panelWidth(this.width);
    }

    @Inject(method = "repositionElements", at = @At("RETURN"))
    private void nebula$restore(CallbackInfo ci) {
        this.width = this.nebula$fullWidth;
    }
}
