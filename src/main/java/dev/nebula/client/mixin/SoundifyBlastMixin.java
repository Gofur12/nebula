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
        var id = sound.getLocation();
        if (!id.getNamespace().equals("minecraft")) return;
        String path = id.getPath();
        if (!path.equals("entity.firework_rocket.blast") && !path.equals("entity.firework_rocket.blast_far")
                && !path.equals("entity.firework_rocket.large_blast") && !path.equals("entity.firework_rocket.large_blast_far")) return;
        if (CrossbowFireworkTracker.consume(sound.getX(), sound.getY(), sound.getZ())
                && SoundifyPlayback.movement("firework_impact", sound.getPitch(), sound.getVolume())) ci.cancel();
    }
}
