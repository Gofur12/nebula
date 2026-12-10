package dev.nebula.client.music.youtube;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.resources.Identifier;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Owns the one active YouTube stream handed to Minecraft's sound engine.
 * The engine remains responsible for device lifecycle, mixing, category volume and OpenAL.
 */
public final class YouTubeMinecraftAudioBridge {
    private static final AtomicReference<YouTubePcmPipeline> ACTIVE_PIPELINE = new AtomicReference<>();
    private static volatile YouTubeMusicSoundInstance activeSound;
    private static boolean paused;

    private YouTubeMinecraftAudioBridge() {}

    public static void play(YouTubePcmPipeline pipeline) {
        if (pipeline == null) return;
        ACTIVE_PIPELINE.set(pipeline);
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

    public static boolean matches(Identifier id) {
        return id != null && "nebula".equals(id.getNamespace())
                && id.getPath().contains("youtube_music_stream");
    }

    public static void pause() { synchronized (YouTubeMinecraftAudioBridge.class) { paused = true; } }
    public static void resume() { synchronized (YouTubeMinecraftAudioBridge.class) { paused = false; YouTubeMinecraftAudioBridge.class.notifyAll(); } }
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
        synchronized (YouTubeMinecraftAudioBridge.class) { paused = false; YouTubeMinecraftAudioBridge.class.notifyAll(); }
        if (sound != null) {
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().stop(sound));
        }
    }
}
