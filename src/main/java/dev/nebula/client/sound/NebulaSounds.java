package dev.nebula.client.sound;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * UI sounds: short synthesized "ticks" (instant attack, ~20 ms decay, 300-700 Hz), modelled on the
 * reference video. The files are bundled ({@code assets/nebulaclient/sounds/ui/*.ogg}); each theme
 * plays them at its own pitch. Can be turned off / volume-adjusted in Settings.
 */
public final class NebulaSounds {
    public enum Kind {
        OPEN("ui.open", 0.85f), CLOSE("ui.close", 0.85f), CLICK("ui.click", 0.8f),
        TOGGLE_ON("ui.toggle_on", 0.85f), TOGGLE_OFF("ui.toggle_off", 0.85f),
        TICK("ui.tick", 0.55f), SWITCH("ui.tick", 0.7f);

        final String id;
        final float gain;

        Kind(String id, float gain) {
            this.id = id;
            this.gain = gain;
        }
    }

    /** Pitch of each theme's voice. */
    private static final Map<String, Float> THEME_PITCH = new HashMap<>();

    static {
        THEME_PITCH.put("nebula_purple", 1.00f);
        THEME_PITCH.put("custom_gradient", 1.00f);
        THEME_PITCH.put("midnight_violet", 0.88f);
        THEME_PITCH.put("dark_magenta", 1.18f);
        THEME_PITCH.put("deep_space", 0.76f);
        THEME_PITCH.put("amoled_black", 1.08f);
    }

    private static final EnumMap<Kind, SoundEvent> EVENTS = new EnumMap<>(Kind.class);
    private static boolean failedOnce;

    private NebulaSounds() {}

    public static void play(Kind kind, String themeId) {
        playPitched(kind, themeId, 1f);
    }

    public static void playPitched(Kind kind, String themeId, float pitchMul) {
        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.sound || cfg.soundVolume <= 0) return;
        try {
            SoundEvent ev = EVENTS.computeIfAbsent(kind, k ->
                    SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, k.id)));
            float pitch = THEME_PITCH.getOrDefault(themeId, 1f) * pitchMul;
            pitch = Math.max(0.5f, Math.min(2.0f, pitch));
            float vol = cfg.soundVolume / 100f * kind.gain;
            // Use the bundled Soundify interaction sample for Nebula UI feedback.
            // Preserve the existing Nebula sound when Soundify UI is disabled.
            if (com.soundify.config.SoundifyUiSettings.enabled()) {
                String cue = switch (kind) {
                    case OPEN -> "chatopen";
                    case CLOSE -> "chatclose";
                    default -> "tab_click";
                };
                if (com.soundify.sound.SoundifyPlayback.ui(cue, pitch, vol)) return;
            }
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ev, pitch, vol));
        } catch (Exception e) {
            if (!failedOnce) {
                failedOnce = true;
                NebulaClient.LOGGER.warn("UI sound failed, sounds stay silent", e);
            }
        }
    }
}
