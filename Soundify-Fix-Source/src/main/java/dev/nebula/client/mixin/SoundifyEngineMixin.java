package dev.nebula.client.mixin;

import com.soundify.sound.audio.EnvironmentChannel;
import java.util.Map;
import net.minecraft.client.sounds.*;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundEngine.class)
public abstract class SoundifyEngineMixin {
    @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;
    @Inject(method = "tick", at = @At("TAIL"))
    private void nebula$updateEnvironment(boolean paused, CallbackInfo ci) {
        if (paused) return;
        for (var entry : instanceToChannel.entrySet()) {
            SoundSource category = entry.getKey().getSource();
            boolean enabled = com.soundify.config.SoundifyUiSettings.active() && category != SoundSource.MUSIC && category != SoundSource.RECORDS
                    && category != SoundSource.UI && category != SoundSource.MASTER && category != SoundSource.VOICE;
            entry.getValue().execute(channel -> ((EnvironmentChannel)(Object)channel).nebula$environment(enabled));
        }
    }
}
