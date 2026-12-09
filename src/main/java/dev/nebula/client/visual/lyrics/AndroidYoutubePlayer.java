package dev.nebula.client.visual.lyrics;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;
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
    private static volatile boolean shuffle;
    // 0 = off, 1 = repeat one, 2 = repeat all.
    private static volatile int repeatMode;
    private static volatile LyricsMusicHub.CatalogTrack currentTrack;
    private static volatile String retryAttemptedVideoId = "";

    private AndroidYoutubePlayer() { }

    public static String status() { return status; }
    public static String title() { return title; }
    public static String artist() { return artist; }
    public static LyricsMusicHub.CatalogTrack currentTrack() { return currentTrack; }
    public static boolean playing() { return playing; }
    public static boolean available() { return available; }
    public static long positionMs() { return readPlayerTime("getCurrentPosition"); }
    public static long durationMs() { return readPlayerTime("getDuration"); }
    public static void seekTo(long positionMs) {
        synchronized (AndroidYoutubePlayer.class) {
            Object current = player;
            if (current == null || !available) return;
            try {
                long duration = readPlayerTime("getDuration");
                long upperBound = duration > 0L ? duration : Integer.MAX_VALUE;
                long boundedPosition = Math.max(0L, Math.min(upperBound, positionMs));
                current.getClass().getMethod("seekTo", int.class)
                        .invoke(current, (int) Math.min(Integer.MAX_VALUE, boundedPosition));
            } catch (Throwable error) {
                status = "Gagal mengubah posisi audio YouTube";
            }
        }
    }

    private static long readPlayerTime(String methodName) {
        Object current = player;
        if (current == null) return 0L;
        try {
            Object value = current.getClass().getMethod(methodName).invoke(current);
            return value instanceof Number number ? Math.max(0L, number.longValue()) : 0L;
        } catch (Throwable ignored) { return 0L; }
    }
    public static synchronized int queueSize() { return QUEUE.size(); }
    public static synchronized String nextQueuedTitle() {
        LyricsMusicHub.CatalogTrack next = QUEUE.peek();
        return next == null ? "" : next.title();
    }
    public static synchronized List<String> queuePreview() {
        return QUEUE.stream().limit(3).map(LyricsMusicHub.CatalogTrack::title).toList();
    }
    public static synchronized List<LyricsMusicHub.CatalogTrack> queueTracks() {
        return List.copyOf(QUEUE);
    }
    public static synchronized void removeQueueIndex(int index) {
        if (index < 0 || index >= QUEUE.size()) return;
        List<LyricsMusicHub.CatalogTrack> tracks = new ArrayList<>(QUEUE);
        tracks.remove(index);
        QUEUE.clear();
        QUEUE.addAll(tracks);
        status = "Track dihapus dari antrean · " + QUEUE.size() + " tersisa";
    }
    public static void playQueueIndex(int index) {
        LyricsMusicHub.CatalogTrack selected;
        synchronized (AndroidYoutubePlayer.class) {
            if (index < 0 || index >= QUEUE.size()) return;
            List<LyricsMusicHub.CatalogTrack> tracks = new ArrayList<>(QUEUE);
            selected = tracks.remove(index);
            QUEUE.clear();
            QUEUE.addAll(tracks);
        }
        play(selected);
    }
    public static void stopPlayback() {
        Object current;
        synchronized (AndroidYoutubePlayer.class) {
            GENERATION.incrementAndGet();
            current = player;
            player = null;
            currentTrack = null;
            title = "";
            artist = "";
            playing = false;
            available = false;
            status = "Playback dihentikan · antrean dipertahankan";
        }
        release(current);
    }
    public static boolean shuffleEnabled() { return shuffle; }
    public static synchronized void toggleShuffle() {
        shuffle = !shuffle;
        status = shuffle ? "Shuffle enabled" : "Shuffle disabled";
    }
    public static int repeatMode() { return repeatMode; }
    public static synchronized void cycleRepeatMode() {
        repeatMode = (repeatMode + 1) % 3;
        status = switch (repeatMode) {
            case 1 -> "Repeat one enabled";
            case 2 -> "Repeat all enabled";
            default -> "Repeat disabled";
        };
    }

    public static synchronized void enqueue(LyricsMusicHub.CatalogTrack track) {
        if (track == null || !validVideoId(track.videoId())) {
            status = "Lagu YouTube tidak valid · tidak ditambahkan ke antrean";
            return;
        }
        if (QUEUE.size() >= 500) {
            status = "Antrean mencapai batas 500 track";
            return;
        }
        QUEUE.add(track);
        status = "Ditambahkan ke antrean · " + QUEUE.size() + " track";
    }

    public static void playNext() {
        LyricsMusicHub.CatalogTrack next;
        synchronized (AndroidYoutubePlayer.class) {
            if (QUEUE.isEmpty()) next = null;
            else if (!shuffle || QUEUE.size() == 1) next = QUEUE.poll();
            else {
                List<LyricsMusicHub.CatalogTrack> tracks = new ArrayList<>(QUEUE);
                int selected = ThreadLocalRandom.current().nextInt(tracks.size());
                next = tracks.remove(selected);
                QUEUE.clear();
                QUEUE.addAll(tracks);
            }
        }
        if (next == null) {
            Object finished;
            synchronized (AndroidYoutubePlayer.class) {
                GENERATION.incrementAndGet();
                finished = player;
                player = null;
                currentTrack = null;
                title = "";
                artist = "";
                available = false;
                playing = false;
                status = "Finished · Queue empty";
            }
            release(finished);
            return;
        }
        play(next);
    }

    public static void skipCurrent() {
        Object current;
        synchronized (AndroidYoutubePlayer.class) {
            GENERATION.incrementAndGet();
            current = player;
            player = null;
            playing = false;
            available = false;
        }
        release(current);
        playNext();
    }

    public static synchronized void clearQueue() {
        QUEUE.clear();
        status = playing ? "Queue cleared · current playback continues" : "Queue cleared";
    }

    /** Retry the selected track after a resolver or Android playback failure. */
    public static void retryCurrent() {
        LyricsMusicHub.CatalogTrack retry;
        synchronized (AndroidYoutubePlayer.class) {
            retry = currentTrack;
            if (retry == null || playing) return;
        }
        play(retry);
    }

    public static void play(LyricsMusicHub.CatalogTrack track) {
        if (track == null || !validVideoId(track.videoId())) {
            status = "ID video YouTube tidak valid";
            return;
        }
        long generation;
        Object previous;
        synchronized (AndroidYoutubePlayer.class) {
            generation = GENERATION.incrementAndGet();
            previous = player;
            player = null;
            currentTrack = track;
            title = safeLabel(track.title(), "Unknown track");
            artist = safeLabel(track.artist(), "Unknown artist");
            available = false;
            status = "Resolving YouTube audio…";
            playing = false;
        }
        release(previous);
        YoutubeStreamResolver.resolveAsync(track.videoId()).whenComplete((stream, error) -> {
            if (generation != GENERATION.get()) return;
            if (error != null || stream == null) {
                synchronized (AndroidYoutubePlayer.class) {
                    if (generation != GENERATION.get()) return;
                    Object failed = player;
                    player = null;
                    playing = false;
                    available = false;
                    status = "YouTube stream unavailable: " + safe(error);
                    release(failed);
                }
                return;
            }
            startAndroidPlayer(stream.url(), stream.userAgent(), track, generation);
        });
    }

    private static void startAndroidPlayer(String url, String userAgent, LyricsMusicHub.CatalogTrack track, long generation) {
        try {
            Class<?> type = Class.forName("android.media.MediaPlayer");
            Object next = type.getConstructor().newInstance();
            try {
                type.getMethod("setAudioStreamType", int.class).invoke(next, 3);
                Map<String, String> headers = new HashMap<>();
                if (userAgent != null && !userAgent.isBlank()) headers.put("User-Agent", userAgent);
                headers.put("Referer", "https://www.youtube.com/");
                try {
                    type.getMethod("setDataSource", String.class, Map.class).invoke(next, url, headers);
                } catch (NoSuchMethodException unsupportedHeaders) {
                    type.getMethod("setDataSource", String.class).invoke(next, url);
                }
                Class<?> preparedType = Class.forName("android.media.MediaPlayer$OnPreparedListener");
                Object prepared = Proxy.newProxyInstance(preparedType.getClassLoader(),
                        new Class<?>[]{preparedType}, listener((proxy, method, args) -> {
                            if (generation != GENERATION.get()) {
                                // A stop/skip can race with prepareAsync after this
                                // player was assigned. Never leave a released player
                                // published as the current instance.
                                if (player == next) player = null;
                                release(next);
                                return null;
                            }
                            synchronized (AndroidYoutubePlayer.class) {
                                if (generation != GENERATION.get()) {
                                    if (player == next) player = null;
                                    release(next);
                                    return null;
                                }
                                if (!invokeNoArgs(next, "start")) {
                                    if (player == next) player = null;
                                    available = false;
                                    playing = false;
                                    status = "Android gagal memulai audio";
                                    release(next);
                                    return null;
                                }
                                // Re-check while holding the same lock used by stop/skip
                                // so a late prepared callback cannot restart stopped audio.
                                if (generation != GENERATION.get()) {
                                    if (player == next) player = null;
                                    release(next);
                                    return null;
                                }
                                player = next;
                                title = safeLabel(track.title(), "Unknown track");
                                artist = safeLabel(track.artist(), "Unknown artist");
                                playing = true;
                                status = "Playing · YouTube Music";
                                available = true;
                                retryAttemptedVideoId = "";
                            }
                            return null;
                        }));
                type.getMethod("setOnPreparedListener", preparedType).invoke(next, prepared);

                Class<?> errorType = Class.forName("android.media.MediaPlayer$OnErrorListener");
                Object errorListener = Proxy.newProxyInstance(errorType.getClassLoader(),
                        new Class<?>[]{errorType}, listener((proxy, method, args) -> {
                            boolean retry = false;
                            synchronized (AndroidYoutubePlayer.class) {
                                if (generation != GENERATION.get()) return true;
                                playing = false;
                                available = false;
                                if (player == next) player = null;
                                release(next);
                                String videoId = track.videoId();
                                int what = args != null && args.length > 1 && args[1] instanceof Number n
                                        ? n.intValue() : -1;
                                int extra = args != null && args.length > 2 && args[2] instanceof Number n
                                        ? n.intValue() : -1;
                                retry = !videoId.equals(retryAttemptedVideoId);
                                if (retry) {
                                    retryAttemptedVideoId = videoId;
                                    status = "Audio error · retrying YouTube stream once…";
                                } else {
                                    status = "Android audio error (" + what + "/" + extra + ")";
                                }
                            }
                            if (retry) play(track);
                            return true;
                        }));
                type.getMethod("setOnErrorListener", errorType).invoke(next, errorListener);

                Class<?> completionType = Class.forName("android.media.MediaPlayer$OnCompletionListener");
                Object completionListener = Proxy.newProxyInstance(completionType.getClassLoader(),
                        new Class<?>[]{completionType}, listener((proxy, method, args) -> {
                            // Serialize completion with stop/skip/play. Otherwise a completion
                            // callback that races with Stop can enqueue and start another track.
                            synchronized (AndroidYoutubePlayer.class) {
                                if (generation != GENERATION.get()) return null;
                                playing = false;
                                available = false;
                                if (player == next) player = null;
                                status = "Finished · YouTube Music";
                                invoke(next, "release");
                                if (repeatMode == 1 && currentTrack != null) {
                                    play(currentTrack);
                                } else {
                                    if (repeatMode == 2) enqueue(track);
                                    playNext();
                                }
                            }
                            return null;
                        }));
                type.getMethod("setOnCompletionListener", completionType).invoke(next, completionListener);

                // The stream resolver and MediaPlayer setup are asynchronous.
                // A newer play/stop/skip may have happened while listeners were
                // being installed; discard this stale instance before publishing it.
                synchronized (AndroidYoutubePlayer.class) {
                    if (generation != GENERATION.get()) {
                        release(next);
                        return;
                    }
                    Object previous = player;
                    player = null;
                    release(previous);
                    player = next;
                    // Publish buffering before prepareAsync: Android may invoke the
                    // prepared callback very quickly on cached or local streams.
                    status = "Buffering · " + track.title();
                    playing = false;
                    available = false;
                    type.getMethod("prepareAsync").invoke(next);
                }
            } catch (Throwable error) {
                if (player == next) player = null;
                release(next);
                throw error;
            }
        } catch (Throwable error) {
            synchronized (AndroidYoutubePlayer.class) {
                // A failed setup may finish after a newer track has started.
                // Only publish failure state for the generation that created it.
                if (generation == GENERATION.get()) {
                    Object failed = player;
                    player = null;
                    release(failed);
                    available = false;
                    playing = false;
                    status = "YouTube player error: " + safe(error);
                }
            }
        }
    }

    /** Play an imported local file or direct audio URL using Android's native decoder. */
    public static void playLocal(String source, String trackTitle, String trackArtist) {
        String mediaSource = source == null ? "" : source.trim();
        if (mediaSource.isBlank() || mediaSource.length() > 4096
                || mediaSource.indexOf('\n') >= 0 || mediaSource.indexOf('\r') >= 0) {
            status = "Sumber audio lokal tidak valid";
            return;
        }
        long generation;
        Object previous;
        synchronized (AndroidYoutubePlayer.class) {
            generation = GENERATION.incrementAndGet();
            previous = player;
            player = null;
            currentTrack = null;
            title = safeLabel(trackTitle, "Local audio");
            artist = safeLabel(trackArtist, "Unknown artist");
            playing = false;
            available = false;
            status = "Membuka audio lokal…";
        }
        release(previous);
        Object next = null;
        try {
            Class<?> type = Class.forName("android.media.MediaPlayer");
            next = type.getConstructor().newInstance();
            type.getMethod("setAudioStreamType", int.class).invoke(next, 3);
            type.getMethod("setDataSource", String.class).invoke(next, mediaSource);
            final Object mediaPlayer = next;
            Class<?> preparedType = Class.forName("android.media.MediaPlayer$OnPreparedListener");
            Object prepared = Proxy.newProxyInstance(preparedType.getClassLoader(),
                    new Class<?>[]{preparedType}, listener((proxy, method, args) -> {
                        synchronized (AndroidYoutubePlayer.class) {
                            if (generation != GENERATION.get()) {
                                if (player == mediaPlayer) player = null;
                                release(mediaPlayer);
                                return null;
                            }
                            if (!invokeNoArgs(mediaPlayer, "start")) {
                                if (player == mediaPlayer) player = null;
                                available = false;
                                playing = false;
                                status = "Android gagal memulai audio lokal";
                                release(mediaPlayer);
                                return null;
                            }
                            player = mediaPlayer;
                            available = true;
                            playing = true;
                            status = "Playing · Audio lokal";
                        }
                        return null;
                    }));
            type.getMethod("setOnPreparedListener", preparedType).invoke(next, prepared);
            Class<?> errorType = Class.forName("android.media.MediaPlayer$OnErrorListener");
            Object errorListener = Proxy.newProxyInstance(errorType.getClassLoader(),
                    new Class<?>[]{errorType}, listener((proxy, method, args) -> {
                        synchronized (AndroidYoutubePlayer.class) {
                            if (generation != GENERATION.get()) return true;
                            if (player == mediaPlayer) player = null;
                            available = false;
                            playing = false;
                            status = "Audio lokal gagal diputar";
                            release(mediaPlayer);
                        }
                        return true;
                    }));
            type.getMethod("setOnErrorListener", errorType).invoke(next, errorListener);
            Class<?> completionType = Class.forName("android.media.MediaPlayer$OnCompletionListener");
            Object completion = Proxy.newProxyInstance(completionType.getClassLoader(),
                    new Class<?>[]{completionType}, listener((proxy, method, args) -> {
                        synchronized (AndroidYoutubePlayer.class) {
                            if (generation != GENERATION.get()) return null;
                            if (player == mediaPlayer) player = null;
                            available = false;
                            playing = false;
                            status = "Finished · Audio lokal";
                            invoke(mediaPlayer, "release");
                        }
                        return null;
                    }));
            type.getMethod("setOnCompletionListener", completionType).invoke(next, completion);
            synchronized (AndroidYoutubePlayer.class) {
                if (generation != GENERATION.get()) {
                    release(next);
                    return;
                }
                player = next;
                status = "Buffering · " + title;
                type.getMethod("prepareAsync").invoke(next);
            }
        } catch (Throwable error) {
            synchronized (AndroidYoutubePlayer.class) {
                if (generation == GENERATION.get()) {
                    if (player == next) player = null;
                    available = false;
                    playing = false;
                    status = "Local audio error: " + safe(error);
                }
            }
            release(next);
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

    private static boolean invokeNoArgs(Object target, String method) {
        if (target == null) return false;
        try {
            target.getClass().getMethod(method).invoke(target);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void release(Object target) {
        if (target == null) return;
        invoke(target, "stop");
        invoke(target, "release");
    }

    public static void pause() {
        synchronized (AndroidYoutubePlayer.class) {
            Object current = player;
            if (current == null || !available || !playing) {
                if (currentTrack != null && !available) status = "Audio masih disiapkan · tunggu buffering selesai";
                return;
            }
            if (current != player || !invokeNoArgs(current, "pause")) {
                status = "Gagal menjeda audio YouTube";
                return;
            }
            playing = false;
            status = "Paused · YouTube Music";
        }
    }

    public static void resume() {
        synchronized (AndroidYoutubePlayer.class) {
            Object current = player;
            if (current == null || !available || playing) {
                if (currentTrack != null && !available) status = "Audio masih disiapkan · tunggu buffering selesai";
                return;
            }
            if (current != player || !invokeNoArgs(current, "start")) {
                status = "Gagal melanjutkan audio YouTube";
                return;
            }
            playing = true;
            status = "Playing · YouTube Music";
        }
    }

    public static void stop() {
        Object current;
        synchronized (AndroidYoutubePlayer.class) {
            GENERATION.incrementAndGet();
            QUEUE.clear();
            current = player;
            player = null;
            currentTrack = null;
            title = "";
            artist = "";
            playing = false;
            available = false;
            status = "Stopped";
        }
        release(current);
    }

    private static boolean validVideoId(String videoId) {
        return videoId != null && videoId.trim().matches("[A-Za-z0-9_-]{11}");
    }

    private static String safeLabel(String value, String fallback) {
        if (value == null || value.isBlank()) return fallback;
        String clean = value.replaceAll("[\\\\p{Cntrl}]", " ").trim();
        return clean.length() > 160 ? clean.substring(0, 160) : clean;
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
