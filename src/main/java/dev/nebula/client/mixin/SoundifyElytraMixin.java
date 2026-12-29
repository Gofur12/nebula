package dev.nebula.client.mixin;

import com.soundify.sound.SoundifyPlayback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class SoundifyElytraMixin {
    @Unique private boolean soundify$wasFlying;
    @Inject(method = "tick", at = @At("TAIL"))
    private void soundify$flight(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer)(Object)this;
        boolean flying = player.isFallFlying();
        if (flying && !soundify$wasFlying && player == Minecraft.getInstance().player)
            SoundifyPlayback.movement("elytra_use", 1.0F, 0.9F);
        soundify$wasFlying = flying;
    }
}
