package dev.nebula.client.visual.lyrics;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Android MediaPlayer adapter loaded reflectively so desktop JVM builds do not
 * require the Android SDK. On Zalith/Android it streams the resolved AAC URL
 * through the host device audio stack.
 */
public final class AndroidYoutubePlayer {
    private static final AtomicLong GENERATION = new AtomicLong();
    private static final Queue<LyricsMusicHub.CatalogTrack> QUEUE = new ArrayDeque<>();
    private static volatile Object player;
    private static volatile String title = "";
    private static volatile String artist = "";
    private static volatile String status = "Idle";
    private static volatile boolean playing;
    private static volatile boolean available;

    private AndroidYoutubePlayer() { }

    public static String status() { return status; }
    public static String title() { return title; }
    public static String artist() { return artist; }
    public static boolean playing() { return playing; }
    public static boolean available() { return available; }
    public static synchronized int queueSize() { return QUEUE.size(); }

    public static synchronized void enqueue(LyricsMusicHub.CatalogTrack track) {
        if (track != null && !track.videoId().isBlank()) QUEUE.add(track);
    }

    public static void playNext() {
        LyricsMusicHub.CatalogTrack next;
        synchronized (AndroidYoutubePlayer.class) { next = QUEUE.poll(); }
        if (next == null) {
            status = "Finished · Queue empty";
            return;
        }
        play(next);
    }

    public static void skipCurrent() {
        GENERATION.incrementAndGet();
        Object current = player;
        player = null;
        release(current);
        playing = false;
        playNext();
    }

    public static synchronized void clearQueue() {
        QUEUE.clear();
    }

    public static void play(LyricsMusicHub.CatalogTrack track) {
        if (track == null || track.videoId().isBlank()) return;
        long generation = GENERATION.incrementAndGet();
        status = "Resolving YouTube audio…";
        playing = false;
        YoutubeStreamResolver.resolveAsync(track.videoId()).whenComplete((stream, error) -> {
            if (generation != GENERATION.get()) return;
            if (error != null || stream == null) {
                status = "YouTube stream unavailable: " + safe(error);
                return;
            }
            startAndroidPlayer(stream.url(), track, generation);
        });
    }

    private static void startAndroidPlayer(String url, LyricsMusicHub.CatalogTrack track, long generation) {
        try {
            Class<?> type = Class.forName("android.media.MediaPlayer");
            Object next = type.getConstructor().newInstance();
            try {
                type.getMethod("setAudioStreamType", int.class).invoke(next, 3);
                type.getMethod("setDataSource", String.class).invoke(next, url);
                Class<?> preparedType = Class.forName("android.media.MediaPlayer$OnPreparedListener");
                Object prepared = Proxy.newProxyInstance(preparedType.getClassLoader(),
                        new Class<?>[]{preparedType}, listener((proxy, method, args) -> {
                            if (generation != GENERATION.get()) {
                                invoke(next, "release");
                                return null;
                            }
                            invoke(next, "start");
                            player = next;
                            title = track.title();
                            artist = track.artist();
                            playing = true;
                            status = "Playing · YouTube Music";
                            available = true;
                            return null;
                        }));
                type.getMethod("setOnPreparedListener", preparedType).invoke(next, prepared);

                Class<?> errorType = Class.forName("android.media.MediaPlayer$OnErrorListener");
                Object errorListener = Proxy.newProxyInstance(errorType.getClassLoader(),
                        new Class<?>[]{errorType}, listener((proxy, method, args) -> {
                            if (generation == GENERATION.get()) {
                                playing = false;
                                if (player == next) player = null;
                                status = "Android audio error";
                                release(next);
                            }
                            return true;
                        }));
                type.getMethod("setOnErrorListener", errorType).invoke(next, errorListener);

                Class<?> completionType = Class.forName("android.media.MediaPlayer$OnCompletionListener");
                Object completionListener = Proxy.newProxyInstance(completionType.getClassLoader(),
                        new Class<?>[]{completionType}, listener((proxy, method, args) -> {
                            if (generation == GENERATION.get()) {
                                playing = false;
                                player = null;
                                status = "Finished · YouTube Music";
                                invoke(next, "release");
                                playNext();
                            }
                            return null;
                        }));
                type.getMethod("setOnCompletionListener", completionType).invoke(next, completionListener);

                Object previous = player;
                player = null;
                release(previous);
                player = next;
                // Publish buffering before prepareAsync: Android may invoke the
                // prepared callback very quickly on cached or local streams.
                status = "Buffering · " + track.title();
                playing = false;
                available = true;
                type.getMethod("prepareAsync").invoke(next);
            } catch (Throwable error) {
                release(next);
                throw error;
            }
        } catch (Throwable error) {
            available = false;
            playing = false;
            status = "In-client audio requires Android MediaPlayer: " + safe(error);
        }
    }

    private static InvocationHandler listener(ListenerCall call) {
        return (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "toString" -> "NebulaMediaPlayerListener";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == (args == null ? null : args[0]);
                    default -> null;
                };
            }
            return call.invoke(proxy, method, args);
        };
    }

    private static void invoke(Object target, String method) {
        if (target == null) return;
        try { target.getClass().getMethod(method).invoke(target); }
        catch (Throwable ignored) { }
    }

    private static void release(Object target) {
        if (target == null) return;
        invoke(target, "stop");
        invoke(target, "release");
    }

    public static void pause() {
        Object current = player;
        if (current == null || !playing) return;
        invoke(current, "pause");
        playing = false;
        status = "Paused · YouTube Music";
    }

    public static void resume() {
        Object current = player;
        if (current == null || playing) return;
        invoke(current, "start");
        playing = true;
        status = "Playing · YouTube Music";
    }

    public static void stop() {
        GENERATION.incrementAndGet();
        synchronized (AndroidYoutubePlayer.class) { QUEUE.clear(); }
        Object current = player;
        player = null;
        release(current);
        playing = false;
        status = "Stopped";
    }

    private static String safe(Throwable error) {
        if (error == null) return "Unknown error";
        Throwable cause = error;
        while (cause.getCause() != null) cause = cause.getCause();
        String message = cause.getMessage();
        if (message == null || message.isBlank()) message = cause.getClass().getSimpleName();
        return message.length() > 90 ? message.substring(0, 90) : message;
    }

    @FunctionalInterface
    private interface ListenerCall {
        Object invoke(Object proxy, Method method, Object[] args) throws Throwable;
    }
}
