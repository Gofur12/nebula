package dev.nebula.client.music.youtube;

import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** Synthetic streamed sound routed into Minecraft's existing music sound category. */
public final class YouTubeMusicSoundInstance extends AbstractSoundInstance {
    public static final ResourceLocation SOUND_ID =
            ResourceLocation.parse("nebula:youtube_music_stream");

    private static final Sound SOUND = new Sound(SOUND_ID,
            random -> 1.0F, random -> 1.0F, 1, Sound.Type.FILE, true, false, 0);

    public YouTubeMusicSoundInstance() {
        super(SOUND_ID, SoundSource.MUSIC, RandomSource.create());
        this.relative = true;
        this.volume = 1.0F;
        this.pitch = 1.0F;
    }

    @Override
    public Sound getSound() {
        return SOUND;
    }
}
