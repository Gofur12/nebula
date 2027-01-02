package com.soundify.sound.audio;

import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;

/** OpenAL effects are optional: unsupported devices retain normal playback. */
public final class ChannelEffects {
    private static long context;
    private static int filter, sendFilter, effect, slot;
    private static boolean unavailable;
    private ChannelEffects() {}

    public static void apply(int source, float amount) { apply(source, amount, 0); }
    public static void apply(int source, float amount, float room) {
        try {
            long current = ALC10.alcGetCurrentContext();
            if (current == 0) return;
            if (current != context) {
                context = current; filter = sendFilter = effect = slot = 0; unavailable = false;
            }
            if (unavailable) return;
            if (amount <= 0.001f && room <= 0.001f) {
                if (filter != 0) AL10.alSourcei(source, EXTEfx.AL_DIRECT_FILTER, 0);
                if (slot != 0) AL11.alSource3i(source, EXTEfx.AL_AUXILIARY_SEND_FILTER, 0, 0, 0);
                return;
            }
            if (filter == 0) {
                long device = ALC10.alcGetContextsDevice(current);
                if (!ALC10.alcIsExtensionPresent(device, "ALC_EXT_EFX")) { unavailable = true; return; }
                AL10.alGetError();
                filter = EXTEfx.alGenFilters();
                EXTEfx.alFilteri(filter, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_LOWPASS);
                sendFilter = EXTEfx.alGenFilters();
                EXTEfx.alFilteri(sendFilter, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_LOWPASS);
                effect = EXTEfx.alGenEffects();
                EXTEfx.alEffecti(effect, EXTEfx.AL_EFFECT_TYPE, EXTEfx.AL_EFFECT_REVERB);
                EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_DECAY_TIME, 1.8f);
                EXTEfx.alEffectf(effect, EXTEfx.AL_REVERB_GAIN, 0.35f);
                slot = EXTEfx.alGenAuxiliaryEffectSlots();
                EXTEfx.alAuxiliaryEffectSloti(slot, EXTEfx.AL_EFFECTSLOT_EFFECT, effect);
                if (AL10.alGetError() != AL10.AL_NO_ERROR) { unavailable = true; return; }
            }
            float a = Math.max(0, Math.min(1, amount));
            EXTEfx.alFilterf(filter, EXTEfx.AL_LOWPASS_GAIN, 1.0f - 0.12f * a);
            EXTEfx.alFilterf(filter, EXTEfx.AL_LOWPASS_GAINHF, 1.0f - 0.92f * a);
            AL10.alSourcei(source, EXTEfx.AL_DIRECT_FILTER, a > 0.001f ? filter : 0);
            float wet = Math.max(a * 0.65f, Math.max(0, Math.min(1, room)));
            EXTEfx.alFilterf(sendFilter, EXTEfx.AL_LOWPASS_GAIN, wet);
            EXTEfx.alFilterf(sendFilter, EXTEfx.AL_LOWPASS_GAINHF, 1.0f - 0.6f * a);
            AL11.alSource3i(source, EXTEfx.AL_AUXILIARY_SEND_FILTER, slot, 0, sendFilter);
            AL10.alGetError();
        } catch (RuntimeException | LinkageError ignored) { unavailable = true; }
    }
    public static void clear(int source) { apply(source, 0); }
}
