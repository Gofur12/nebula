package dev.nebula.client.mixin;

import com.mojang.blaze3d.audio.Channel;
import com.soundify.sound.audio.ChannelEffects;
import com.soundify.sound.audio.UnderwaterFadeState;
import org.lwjgl.openal.AL10;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Channel.class)
public abstract class SoundifyChannelMixin implements com.soundify.sound.audio.EnvironmentChannel {
    @Unique private boolean nebula$environment;
    @Unique private float nebula$lastWater = -1, nebula$lastRoom = -1;
    @Shadow @Final private int source;
    @Unique private float nebula$basePitch = 1.0f;
    @Inject(method = "setPitch", at = @At("TAIL"))
    private void nebula$pitch(float pitch, CallbackInfo ci) {
        nebula$basePitch = pitch;
        if (nebula$environment) nebula$apply();
    }
    @Inject(method = "play", at = @At("HEAD"))
    private void nebula$play(CallbackInfo ci) {
        if (nebula$environment) nebula$apply();
    }
    @Unique private void nebula$apply() {
        float amount = nebula$environment ? UnderwaterFadeState.amount() : 0;
        float room = nebula$environment ? com.soundify.sound.audio.RoomReverb.amount() : 0;
        if (Math.abs(amount - nebula$lastWater) > 0.001f || Math.abs(room - nebula$lastRoom) > 0.001f) {
            ChannelEffects.apply(source, amount, room);
            nebula$lastWater = amount; nebula$lastRoom = room;
        }
        AL10.alSourcef(source, AL10.AL_PITCH, Math.max(0.05f, nebula$basePitch * (1 - 0.15f * amount)));
    }
    @Override public void nebula$environment(boolean enabled) {
        if (!enabled && !nebula$environment) return;
        nebula$environment = enabled;
        nebula$apply();
    }
    @Inject(method = {"stop", "destroy"}, at = @At("HEAD"))
    private void nebula$stop(CallbackInfo ci) {
        if (nebula$environment) ChannelEffects.clear(source);
        nebula$basePitch = 1.0f;
        nebula$environment = false;
        nebula$lastWater = nebula$lastRoom = -1;
    }
}
