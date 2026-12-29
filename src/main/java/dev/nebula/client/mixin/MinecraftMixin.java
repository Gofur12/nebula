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

    /** Air swings do not pass through MultiPlayerGameMode.attack. */
    @Inject(method = "startAttack", at = @At("HEAD"), require = 0)
    private void soundify$airSwing(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = (Minecraft) (Object) this;
        if (client.player == null || client.level == null || client.screen != null
                || client.hitResult == null || client.hitResult.getType() != net.minecraft.world.phys.HitResult.Type.MISS) return;
        var held = client.player.getMainHandItem();
        String cue = held.is(net.minecraft.tags.ItemTags.SWORDS) ? "sword_swing"
                : held.is(net.minecraft.tags.ItemTags.AXES) ? "axe_swing"
                : held.is(net.minecraft.world.item.Items.MACE) ? "mace_swing"
                : held.is(net.minecraft.world.item.Items.TRIDENT) ? "trident_swing"
                : held.isEmpty() ? "stick_swing" : "tool_swing";
        com.soundify.sound.SoundifyPlayback.combat(cue, 1.0F, 0.7F);
    }
}
