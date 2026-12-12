package dev.nebula.client.music;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.music.model.NowPlaying;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Optional bridge to LyricsZymu's existing MediaManager.
 *
 * <p>It deliberately delegates all playback, provider polling, lyric fetching,
 * and audio ownership to LyricsZymu. This class only samples the manager and
 * publishes immutable Nebula snapshots. Reflection keeps the bridge buildable
 * while the source mod is being merged; it activates only when the source
 * classes are present in the same mod classloader.</p>
 */
public final class LyricsZymuRuntimeBackend implements MusicSubsystem.Backend {
    private static final String MANAGER_CLASS = "Dev.lyricszymu.media.MediaManager";

    private final Object manager;
    private final Method loadConfig;
    private final Method start;
    private final Method stop;
    private final Object sourceBackend;
    private final Method closeSourceBackend;
    private final Method track;
    private final Method lyrics;
    private final Method lyricsState;
    private final Method position;
    private final Method isPlaying;
    private final Method cover;
    private final Method coverSeq;
    private long lastArtworkSequence = Long.MIN_VALUE;
    private Object lastSourceLyrics;
    private List<NowPlaying.Line> lastMappedLines = List.of();
    private boolean initialized;

    private LyricsZymuRuntimeBackend(Class<?> managerType) throws ReflectiveOperationException {
        Method get = managerType.getMethod("get");
        this.manager = get.invoke(null);
        Class<?> configType = Class.forName("Dev.lyricszymu.config.ConfigManager", false, managerType.getClassLoader());
        this.loadConfig = configType.getMethod("load");
        this.start = managerType.getMethod("start");
        this.stop = managerType.getMethod("stop");
        Field backendField = managerType.getDeclaredField("smtc");
        backendField.setAccessible(true);
        this.sourceBackend = backendField.get(manager);
        this.closeSourceBackend = this.sourceBackend.getClass().getMethod("close");
        this.track = managerType.getMethod("track");
        this.lyrics = managerType.getMethod("lyrics");
        this.lyricsState = managerType.getMethod("lyricsState");
        this.position = managerType.getMethod("position");
        this.isPlaying = managerType.getMethod("isPlaying");
        this.cover = managerType.getMethod("cover");
        this.coverSeq = managerType.getMethod("coverSeq");
    }

    /** Returns null when LyricsZymu has not yet been merged into this runtime. */
    public static LyricsZymuRuntimeBackend createIfPresent() {
        try {
            return new LyricsZymuRuntimeBackend(Class.forName(
                    MANAGER_CLASS, false, LyricsZymuRuntimeBackend.class.getClassLoader()));
        } catch (ClassNotFoundException absent) {
            return null;
        } catch (ReflectiveOperationException incompatible) {
            NebulaClient.LOGGER.warn("LyricsZymu classes were found but its MediaManager API is incompatible", incompatible);
            return null;
        }
    }

    @Override
    public synchronized void initialize() {
        if (initialized) {
            return;
        }
        // Load LyricsZymu settings (including the Android bridge port/URLs) before
        // its worker starts polling. Nebula does not run LyricsZymuClient's initializer.
        invoke(loadConfig);
        invoke(start);
        initialized = true;
    }

    /** Called from END_CLIENT_TICK; does not create a polling or audio thread. */
    public void tick() {
        if (!initialized) {
            return;
        }
        try {
            Object sourceTrack = track.invoke(manager);
            if (sourceTrack == null) {
                NebulaClient.publishMusicSnapshot(NowPlaying.EMPTY);
                lastSourceLyrics = null;
                lastMappedLines = List.of();
                NebulaClient.publishMusicArtwork(-1L, new byte[0]);
                lastArtworkSequence = Long.MIN_VALUE;
                return;
            }

            String title = stringField(sourceTrack, "title");
            String artist = stringField(sourceTrack, "artist");
            String album = optionalStringField(sourceTrack, "album");
            String sourceApp = optionalStringField(sourceTrack, "sourceApp");
            String trackId = invokeString(sourceTrack, "key", artist + "\u0000" + title);
            long duration = Math.max(0L, numberField(sourceTrack, "durationMs", 0L));
            long adjustedPosition = Math.max(0L, ((Number) position.invoke(manager)).longValue());
            boolean playing = Boolean.TRUE.equals(isPlaying.invoke(manager));

            Object sourceLyrics = lyrics.invoke(manager);
            if (sourceLyrics != lastSourceLyrics) {
                lastMappedLines = copyLines(sourceLyrics);
                lastSourceLyrics = sourceLyrics;
            }
            List<NowPlaying.Line> lines = lastMappedLines;
            NowPlaying.LyricsState state = mapLyricsState(lyricsState.invoke(manager), sourceLyrics);
            long now = System.currentTimeMillis();

            NebulaClient.publishMusicSnapshot(new NowPlaying(
                    trackId, title, artist, album, sourceApp, duration, playing, adjustedPosition, now, lines, state));
            publishArtworkIfChanged();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu snapshot update failed", failure);
        }
    }

    @Override
    public synchronized void shutdown() {
        if (!initialized) {
            return;
        }
        try {
            invoke(stop);
        } finally {
            try {
                closeSourceBackend.invoke(sourceBackend);
            } catch (ReflectiveOperationException failure) {
                NebulaClient.LOGGER.debug("LyricsZymu media backend cleanup failed", failure);
            }
            initialized = false;
            lastSourceLyrics = null;
            lastMappedLines = List.of();
            NebulaClient.publishMusicSnapshot(NowPlaying.EMPTY);
            NebulaClient.publishMusicArtwork(-1L, new byte[0]);
            lastArtworkSequence = Long.MIN_VALUE;
        }
    }

    public boolean playPause() { return command("playPause"); }
    public boolean next() { return command("next"); }
    public boolean previous() { return command("previous"); }

    public boolean seek(long positionMs) {
        try {
            Method method = manager.getClass().getMethod("seek", long.class);
            method.invoke(manager, Math.max(0L, positionMs));
            return true;
        } catch (ReflectiveOperationException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu seek command is unavailable", failure);
            return false;
        }
    }

    private void publishArtworkIfChanged() throws ReflectiveOperationException {
        long sequence = ((Number) coverSeq.invoke(manager)).longValue();
        if (sequence == lastArtworkSequence) {
            return;
        }
        Object value = cover.invoke(manager);
        byte[] bytes = value instanceof byte[] data ? data : new byte[0];
        NebulaClient.publishMusicArtwork(sequence, bytes);
        lastArtworkSequence = sequence;
    }

    private boolean command(String name) {
        try {
            manager.getClass().getMethod(name).invoke(manager);
            return true;
        } catch (ReflectiveOperationException failure) {
            NebulaClient.LOGGER.debug("LyricsZymu {} command is unavailable", name, failure);
            return false;
        }
    }

    private static List<NowPlaying.Line> copyLines(Object sourceLyrics) throws ReflectiveOperationException {
        if (sourceLyrics == null) {
            return List.of();
        }
        Object value = field(sourceLyrics, "lines");
        if (!(value instanceof Iterable<?> iterable)) {
            return List.of();
        }

        List<NowPlaying.Line> result = new ArrayList<>();
        for (Object sourceLine : iterable) {
            if (sourceLine == null) {
                continue;
            }
            long startMs = numberField(sourceLine, "start", 0L);
            long endMs = numberField(sourceLine, "end", -1L);
            String text = stringField(sourceLine, "text");
            Object wordValue = field(sourceLine, "words");
            List<String> words = new ArrayList<>();
            List<Long> wordTimes = new ArrayList<>();
            List<Long> wordEnds = new ArrayList<>();
            if (wordValue instanceof Iterable<?> sourceWords) {
                for (Object word : sourceWords) {
                    if (word == null) {
                        continue;
                    }
                    words.add(stringField(word, "text"));
                    wordTimes.add(numberField(word, "start", startMs));
                    wordEnds.add(numberField(word, "end", -1L));
                }
            }
            long[] starts = null;
            long[] ends = null;
            if (!wordTimes.isEmpty()) {
                starts = new long[wordTimes.size()];
                ends = new long[wordEnds.size()];
                for (int i = 0; i < starts.length; i++) {
                    starts[i] = wordTimes.get(i);
                    ends[i] = wordEnds.get(i);
                }
            }
            result.add(new NowPlaying.Line(startMs, endMs, text, words.toArray(String[]::new), starts, ends));
        }
        return List.copyOf(result);
    }

    private static NowPlaying.LyricsState mapLyricsState(Object state, Object sourceLyrics) {
        if (sourceLyrics == null || state == null) {
            return state != null && state.toString().equalsIgnoreCase("SEARCHING")
                    ? NowPlaying.LyricsState.LOADING : NowPlaying.LyricsState.NONE;
        }
        String value = state.toString();
        if (value.equalsIgnoreCase("SEARCHING")) {
            return NowPlaying.LyricsState.LOADING;
        }
        if (value.equalsIgnoreCase("NOT_FOUND")) {
            return NowPlaying.LyricsState.NOT_FOUND;
        }
        if (value.equalsIgnoreCase("ERROR")) {
            return NowPlaying.LyricsState.ERROR;
        }
        return NowPlaying.LyricsState.SYNCED;
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getField(name);
        return field.get(target);
    }

    private static String stringField(Object target, String name) throws ReflectiveOperationException {
        Object value = field(target, name);
        return value == null ? "" : value.toString();
    }

    private static String optionalStringField(Object target, String name) {
        try {
            Object value = field(target, name);
            return value == null ? "" : value.toString();
        } catch (ReflectiveOperationException ignored) {
            return "";
        }
    }

    private static long numberField(Object target, String name, long fallback) throws ReflectiveOperationException {
        Object value = field(target, name);
        return value instanceof Number number ? number.longValue() : fallback;
    }

    private static String invokeString(Object target, String name, String fallback) {
        try {
            Object value = target.getClass().getMethod(name).invoke(target);
            return value == null ? fallback : value.toString();
        } catch (ReflectiveOperationException ignored) {
            return fallback;
        }
    }

    private void invoke(Method method) {
        try {
            method.invoke(manager);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not invoke LyricsZymu MediaManager." + method.getName(), failure);
        }
    }
}
