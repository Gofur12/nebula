package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/** Nebula-native lyrics workspace backed by the existing Music Hub lyric engine. */
public final class LyricsPage {
    private static final String MEDIA = "dev.nebulamusicmusic.media.MediaManager";
    private static final String CONFIG = "dev.nebulamusicmusic.config.ConfigManager";
    private LyricsPage() {}

    private static Class<?> type(String name) throws ReflectiveOperationException { return Class.forName(name); }
    private static Object call(Class<?> owner, Object target, String name, Class<?>[] args, Object... values)
            throws ReflectiveOperationException { return owner.getMethod(name, args).invoke(target, values); }
    private static Object field(Object target, String name) throws ReflectiveOperationException {
        Field f = target.getClass().getField(name);
        return f.get(target);
    }
    private static String str(Object value, String fallback) { return value == null ? fallback : String.valueOf(value); }

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:nebula-lyrics";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = Math.max(80, w - 14), cy = top + 2;
        try {
            Class<?> mediaType = type(MEDIA);
            Object media = call(mediaType, null, "get", new Class<?>[0]);
            Object track = call(mediaType, media, "track", new Class<?>[0]);
            Object lyrics = call(mediaType, media, "lyrics", new Class<?>[0]);
            boolean playing = Boolean.TRUE.equals(call(mediaType, media, "isPlaying", new Class<?>[0]));
            boolean ready = Boolean.TRUE.equals(call(mediaType, media, "isPlaybackReady", new Class<?>[0]));
            boolean buffering = Boolean.TRUE.equals(call(mediaType, media, "isBuffering", new Class<?>[0]));
            long position = ((Number) call(mediaType, media, "position", new Class<?>[0])).longValue();

            ui.card(px, cy, pw, 54, 10, true);
            ui.text("NEBULA LYRICS", px + 10, cy + 8, Ui.TEXT);
            ui.text("Synchronized lyrics and visual styles", px + 10, cy + 23, Ui.DIM);
            ui.text(track == null ? "No active track" : ui.fit(str(field(track, "title"), "Unknown track")
                    + "  ·  " + str(field(track, "artist"), "Unknown artist"), pw - 20),
                    px + 10, cy + 39, Ui.dim(0.82f));
            cy += 62;

            cy = ui.section("Playback sync", px, cy, pw);
            ui.card(px, cy, pw, 43, 8, false);
            String state = track == null ? "Waiting for music" : buffering ? "Buffering" : ready ? "Synced" : playing ? "Preparing playback" : "Paused";
            ui.text(state, px + 8, cy + 7, ready ? Ui.TEXT : Ui.DIM);
            ui.text(position < 0 ? "--:--" : format(position), px + 8, cy + 22, Ui.DIM);
            int bw = Math.max(38, (pw - 28) / 3);
            if (ui.button("lyrics:previous", px + pw - (bw + 5) * 3, cy + 12, bw, 20, "Prev", false))
                call(mediaType, media, "previous", new Class<?>[0]);
            if (ui.button("lyrics:toggle", px + pw - (bw + 5) * 2, cy + 12, bw, 20, playing ? "Pause" : "Play", true))
                call(mediaType, media, "playPause", new Class<?>[0]);
            if (ui.button("lyrics:next", px + pw - bw - 7, cy + 12, bw, 20, "Next", false))
                call(mediaType, media, "next", new Class<?>[0]);
            cy += 49;

            cy = ui.section("Lyrics", px, cy, pw);
            if (lyrics == null) {
                ui.card(px, cy, pw, 48, 8, false);
                ui.text("Lyrics are not available yet.", px + 9, cy + 9, Ui.TEXT);
                ui.text("Try fetching again when a track is active.", px + 9, cy + 25, Ui.DIM);
                cy += 54;
            } else {
                @SuppressWarnings("unchecked")
                List<Object> lines = (List<Object>) field(lyrics, "lines");
                boolean synced = Boolean.TRUE.equals(field(lyrics, "synced"));
                ui.card(px, cy, pw, 30, 8, false);
                ui.text(synced ? "Timed lyrics" : "Plain / estimated timing", px + 8, cy + 9, Ui.TEXT);
                ui.text("Source: " + str(field(lyrics, "source"), "Unknown"), px + 8, cy + 19, Ui.DIM);
                cy += 36;
                int current = ((Number) call(lyrics.getClass(), lyrics, "indexOfLastStartedBefore",
                        new Class<?>[]{long.class}, Math.max(0L, position))).intValue();
                int start = Math.max(0, current - 2);
                int end = Math.min(lines.size(), start + 7);
                if (lines.isEmpty()) {
                    ui.text("No lyric lines found.", px + 4, cy, Ui.DIM);
                    cy += 20;
                } else {
                    for (int i = start; i < end; i++) {
                        Object line = lines.get(i);
                        boolean active = i == current;
                        ui.card(px, cy, pw, 27, 7, active);
                        ui.text(ui.fit(str(field(line, "text"), ""), pw - 18), px + 8, cy + 9, active ? Ui.TEXT : Ui.DIM);
                        cy += 31;
                    }
                }
            }

            cy = ui.section("Sync adjustment", px, cy + 2, pw);
            int offset = ((Number) call(mediaType, media, "songLyricOffsetMs", new Class<?>[0])).intValue();
            ui.card(px, cy, pw, 38, 8, false);
            ui.text("Song offset: " + offset + " ms", px + 8, cy + 6, Ui.TEXT);
            int half = Math.max(30, (pw - 24) / 3);
            if (ui.button("lyrics:offset:minus", px + 8, cy + 19, half, 16, "-100 ms", false))
                call(mediaType, media, "adjustSongLyricOffsetMs", new Class<?>[]{int.class}, -100);
            if (ui.button("lyrics:offset:reset", px + 12 + half, cy + 19, half, 16, "Reset", false))
                call(mediaType, media, "resetSongLyricOffsetMs", new Class<?>[0]);
            if (ui.button("lyrics:offset:plus", px + 16 + half * 2, cy + 19, half, 16, "+100 ms", false))
                call(mediaType, media, "adjustSongLyricOffsetMs", new Class<?>[]{int.class}, 100);
            cy += 44;

            cy = ui.section("Lyrics visual style", px, cy, pw);
            Class<?> configManager = type(CONFIG);
            Object config = call(configManager, null, "get", new Class<?>[0]);
            Field styleField = config.getClass().getField("lyricsStyle");
            Object style = styleField.get(config);
            Object[] styles = style.getClass().getEnumConstants();
            String[] labels = {"Sky", "Floating", "Screen", "Wall", "World 3D", "Kinetic", "Collage Pop", "Sticker Pulse", "Sparkle Drift"};
            int selected = ((Enum<?>) style).ordinal();
            int columns = 3, gap = 4, cellW = (pw - gap * 2) / columns;
            for (int i = 0; i < styles.length; i++) {
                final int index = i;
                String label = i < labels.length ? labels[i] : ((Enum<?>) styles[i]).name();
                if (ui.button("lyrics:style:" + i, px + (i % columns) * (cellW + gap),
                        cy + (i / columns) * 21, cellW, 18, label, selected == i)) {
                    styleField.set(config, styles[index]);
                    call(configManager, null, "save", new Class<?>[0]);
                }
            }
            cy += ((styles.length + columns - 1) / columns) * 21 + 4;

            if (ui.button("lyrics:refetch", px, cy, pw, 20, "Fetch / refresh lyrics", true))
                call(mediaType, media, "refetch", new Class<?>[0]);
            cy += 25;
            if (ui.button("lyrics:resync", px, cy, pw, 20, "Resynchronize lyrics", false))
                call(mediaType, media, "resync", new Class<?>[0]);
            cy += 25;
            ui.text("The original lyric engine and all nine rendering styles remain responsible for playback synchronization and effects.", px + 2, cy, Ui.dim(0.68f));
            cy += 18;
        } catch (ReflectiveOperationException | RuntimeException error) {
            ui.card(px, cy, pw, 46, 9, false);
            ui.text("Lyrics Hub could not be loaded.", px + 9, cy + 9, Ui.TEXT);
            ui.text(ui.fit(error.getClass().getSimpleName() + ": " + str(error.getMessage(), "unavailable"), pw - 18), px + 9, cy + 25, Ui.DIM);
            cy += 52;
        }
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static String format(long ms) {
        long seconds = Math.max(0L, ms) / 1000L;
        return String.format("%d:%02d", seconds / 60L, seconds % 60L);
    }
}
