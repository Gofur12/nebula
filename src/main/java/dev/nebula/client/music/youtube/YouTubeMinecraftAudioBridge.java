package dev.nebula.client.music.youtube;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.resources.Identifier;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Owns the one active YouTube stream handed to Minecraft's sound engine.
 * The engine remains responsible for device lifecycle, mixing, category volume and OpenAL.
 */
public final class YouTubeMinecraftAudioBridge {
    private static final AtomicReference<YouTubePcmPipeline> ACTIVE_PIPELINE = new AtomicReference<>();
    private static volatile YouTubeMusicSoundInstance activeSound;
    private static boolean paused;
    private static volatile int volumePercent = 100;
    private static final AtomicBoolean PLAYBACK_ENDED = new AtomicBoolean();

    private YouTubeMinecraftAudioBridge() {}

    public static void play(YouTubePcmPipeline pipeline) {
        if (pipeline == null) return;
        ACTIVE_PIPELINE.set(pipeline);
        PLAYBACK_ENDED.set(false);
        synchronized (YouTubeMinecraftAudioBridge.class) { paused = false; YouTubeMinecraftAudioBridge.class.notifyAll(); }
        Minecraft client = Minecraft.getInstance();
        YouTubeMusicSoundInstance previous = activeSound;
        if (previous != null) client.getSoundManager().stop(previous);
        YouTubeMusicSoundInstance next = new YouTubeMusicSoundInstance();
        activeSound = next;
        client.getSoundManager().play(next);
    }

    public static AudioStream openStream() {
        YouTubePcmPipeline pipeline = ACTIVE_PIPELINE.get();
        return pipeline == null ? null : new YouTubePcmAudioStream(pipeline);
    }

    static void markPlaybackEnded(YouTubePcmPipeline pipeline) {
        if (pipeline != null && ACTIVE_PIPELINE.get() == pipeline
                && pipeline.status().state() == YouTubePcmPipeline.State.FINISHED) {
            PLAYBACK_ENDED.set(true);
        }
    }

    public static boolean consumePlaybackEnded() {
        return PLAYBACK_ENDED.getAndSet(false);
    }

    public static boolean matches(Identifier id) {
        return id != null && "nebula".equals(id.getNamespace())
                && id.getPath().contains("youtube_music_stream");
    }

    public static void pause() { synchronized (YouTubeMinecraftAudioBridge.class) { paused = true; } }
    public static void resume() { synchronized (YouTubeMinecraftAudioBridge.class) { paused = false; YouTubeMinecraftAudioBridge.class.notifyAll(); } }
    public static int volumePercent() { return volumePercent; }
    public static void setVolumePercent(int value) { volumePercent = Math.max(0, Math.min(100, value)); }
    public static boolean isPaused() { synchronized (YouTubeMinecraftAudioBridge.class) { return paused; } }
    static boolean awaitPlayback() {
        synchronized (YouTubeMinecraftAudioBridge.class) {
            while (paused && ACTIVE_PIPELINE.get() != null) {
                try { YouTubeMinecraftAudioBridge.class.wait(100L); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); return false; }
            }
            return ACTIVE_PIPELINE.get() != null;
        }
    }
    public static void stop() {
        YouTubeMusicSoundInstance sound = activeSound;
        activeSound = null;
        ACTIVE_PIPELINE.set(null);
        PLAYBACK_ENDED.set(false);
        synchronized (YouTubeMinecraftAudioBridge.class) { paused = false; YouTubeMinecraftAudioBridge.class.notifyAll(); }
        if (sound != null) {
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().stop(sound));
        }
    }
}
