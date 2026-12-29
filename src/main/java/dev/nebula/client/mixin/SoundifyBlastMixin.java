package dev.nebula.client.mixin;

import com.soundify.sound.CrossbowFireworkTracker;
import com.soundify.sound.SoundifyPlayback;
import com.soundify.config.SoundifyUiSettings;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundManager.class)
public abstract class SoundifyBlastMixin {
    @Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
    private void soundify$fireworkBlast(SoundInstance sound, CallbackInfo ci) {
        if (!SoundifyUiSettings.enabled()) return;
        // Sound identifier mapping changed in 1.21.11; keep vanilla blast until verified.
    }
}
