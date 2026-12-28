package dev.nebulamusicmusic.com.soundify.audio;

/** Preview an original Soundify event by catalog entry, without changing music playback. */
public final class SoundifyPreview {
    private SoundifyPreview() {}

    public static boolean play(SoundifyCatalog.Entry entry, float volume) {
        if (entry == null || entry.id() == null || !entry.id().matches("[a-z0-9_./-]+")) {
            return false;
        }
        return SoundifyAudio.play(entry.id(), 1.0F, volume);
    }
}
