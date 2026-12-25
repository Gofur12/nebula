package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Nebula-native Music workspace.
 *
 * Music Hub is compiled in its own intermediary-mapped Gradle module, so this page deliberately
 * uses reflection at the boundary instead of introducing an invalid compile-time dependency
 * from the Mojang-mapped client source set.
 */
public final class MusicPage {
    private static final String HUB = "dev.nebulamusicmusic.media.NativeMusicHub";
    private static final String PLAYER = "dev.nebulamusicmusic.media.NativeAudioPlayer";

    private MusicPage() {}

    private static Class<?> type(String name) throws ReflectiveOperationException {
        return Class.forName(name);
    }

    private static Object invoke(Class<?> owner, Object target, String name, Class<?>[] types, Object... args)
            throws ReflectiveOperationException {
        Method method = owner.getMethod(name, types);
        return method.invoke(target, args);
    }

    private static Object staticCall(String owner, String name, Class<?>[] types, Object... args)
            throws ReflectiveOperationException {
        return invoke(type(owner), null, name, types, args);
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getField(name);
        return field.get(target);
    }

    private static Object channel(Class<?> hub, int index) throws ReflectiveOperationException {
        Class<?> channelType = type(HUB + "$Channel");
        Object[] values = channelType.getEnumConstants();
        return values[Math.max(0, Math.min(values.length - 1, index))];
    }

    private static String text(Object value, String fallback) {
        return value == null ? fallback : String.valueOf(value);
    }

    private static int coverCard(Ui ui, int x, int y, int w) throws ReflectiveOperationException {
        int size = Math.max(48, Math.min(112, w - 20));
        ui.card(x, y, w, size + 16, 9, false);
        Class<?> art = type("dev.nebulamusicmusic.gui.CoverArt");
        if (Boolean.TRUE.equals(invoke(art, null, "ready", new Class<?>[0]))) {
            Identifier id = (Identifier) invoke(art, null, "id", new Class<?>[0]);
            ui.g.blit(RenderPipelines.GUI_TEXTURED, id, x + (w - size) / 2, y + 8,
                    0f, 0f, size, size, size, size);
        } else {
            ui.text(ui.fit("Cover belum tersedia", w - 20), x + 10, y + size / 2 + 4, Ui.DIM);
        }
        return y + size + 24;
    }

    private static int lyricsCard(Ui ui, int x, int y, int w) throws ReflectiveOperationException {
        ui.card(x, y, w, 62, 9, false);
        Class<?> media = type("dev.nebulamusicmusic.media.MediaManager");
        Object manager = invoke(media, null, "get", new Class<?>[0]);
        Object lyrics = invoke(media, manager, "lyrics", new Class<?>[0]);
        if (lyrics == null) {
            ui.text("Lirik belum tersedia", x + 10, y + 26, Ui.DIM);
            return y + 70;
        }
        long position = (Long) invoke(media, manager, "positionRaw", new Class<?>[0]);
        int index = (Integer) invoke(lyrics.getClass(), lyrics, "indexOfLastStartedBefore",
                new Class<?>[]{long.class}, position);
        Field linesField = lyrics.getClass().getDeclaredField("lines");
        linesField.setAccessible(true);
        List<?> lines = (List<?>) linesField.get(lyrics);
        for (int row = 0; row < 3 && lines != null; row++) {
            int i = index - 1 + row;
            if (i < 0 || i >= lines.size()) continue;
            String line = text(field(lines.get(i), "text"), "");
            ui.text(ui.fit(line, w - 20), x + 10, y + 9 + row * 18, row == 1 ? Ui.TEXT : Ui.DIM);
        }
        return y + 70;
    }

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:nebula-music";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = Math.max(80, w - 14);
        int cy = top + 2;

        try {
            Class<?> hub = type(HUB);
            Class<?> playerType = type(PLAYER);
            Class<?> channelType = type(HUB + "$Channel");
            Object[] channels = channelType.getEnumConstants();
            if (channels == null || channels.length == 0) {
                ui.text("Music Hub is unavailable.", px + 4, cy, Ui.DIM);
                ui.endScroll(id, x, y, w, h, cy + 20);
                return;
            }

            int selected = Math.max(0, Math.min(channels.length - 1, st.musicChannel));
            Object selectedChannel = channels[selected];
            invoke(hub, null, "ensureInitial", new Class<?>[]{channelType, Runnable.class}, selectedChannel, null);

            Object player = invoke(playerType, null, "get", new Class<?>[0]);
            Object active = invoke(playerType, player, "activeTrack", new Class<?>[0]);
            boolean playing = Boolean.TRUE.equals(invoke(playerType, player, "isPlaying", new Class<?>[0]));

            ui.card(px, cy, pw, 60, 10, true);
            ui.text("NEBULA MUSIC", px + 10, cy + 8, Ui.TEXT);
            ui.text("Music, playlists and lyrics in the Nebula design system.", px + 10, cy + 23, Ui.DIM);
            String now = active == null ? "Nothing is playing"
                    : text(field(active, "title"), "Unknown track") + "  ·  " + text(field(active, "artist"), "Unknown artist");
            ui.text(ui.fit(now, pw - 20), px + 10, cy + 40, Ui.dim(0.82f));
            cy += 68;

            cy = ui.section("Now playing", px, cy, pw);
            ui.card(px, cy, pw, 54, 9, false);
            ui.text(active == null ? "No active track" : ui.fit(text(field(active, "title"), "Unknown track"), pw - 20), px + 9, cy + 8, Ui.TEXT);
            ui.text(active == null ? "Choose a track below" : ui.fit(text(field(active, "artist"), "Unknown artist"), pw - 20), px + 9, cy + 22, Ui.DIM);
            int third = Math.max(1, (pw - 28) / 3);
            if (ui.button("music:previous", px + 8, cy + 34, third, 16, "Previous", false))
                invoke(playerType, player, "previous", new Class<?>[0]);
            if (ui.button("music:playpause", px + 10 + third, cy + 34, third, 16, playing ? "Pause" : "Play", true))
                invoke(playerType, player, "playPause", new Class<?>[0]);
            if (ui.button("music:next", px + 12 + third * 2, cy + 34, third, 16, "Next", false))
                invoke(playerType, player, "next", new Class<?>[0]);
            cy += 62;

            if (ui.button("music:view:cover", px, cy, pw / 2 - 2, 18, "Cover", !st.musicShowLyrics))
                st.musicShowLyrics = false;
            if (ui.button("music:view:lyrics", px + pw / 2 + 2, cy, pw / 2 - 2, 18, "Lirik", st.musicShowLyrics))
                st.musicShowLyrics = true;
            cy += 22;
            cy = st.musicShowLyrics ? lyricsCard(ui, px, cy, pw) : coverCard(ui, px, cy, pw);

            cy = ui.section("Library", px, cy, pw);
            int tabGap = 4;
            int tabW = Math.max(1, (pw - tabGap * (channels.length - 1)) / channels.length);
            for (int i = 0; i < channels.length; i++) {
                final int index = i;
                String label = text(field(channels[i], "label"), channels[i].toString());
                if (ui.button("music:channel:" + i, px + i * (tabW + tabGap), cy, tabW, 18, label, selected == i)) {
                    st.musicChannel = index;
                    st.musicSearch = "";
                    invoke(hub, null, "ensureInitial", new Class<?>[]{channelType, Runnable.class}, channels[index], null);
                }
            }
            cy += 24;

            StringBuilder query = ui.textField("music:search", px, cy, Math.max(20, pw - 58), 20, "Search music...");
            if (query.length() > 0) st.musicSearch = query.toString();
            if (ui.button("music:search:go", px + pw - 54, cy, 54, 20, "Search", true)) {
                st.musicSearch = query.toString().trim();
                invoke(hub, null, "search", new Class<?>[]{channelType, String.class, Runnable.class}, selectedChannel, st.musicSearch, null);
            }
            cy += 26;

            String status = text(invoke(hub, null, "status", new Class<?>[0]), "Browse music");
            boolean loading = Boolean.TRUE.equals(invoke(hub, null, "loading", new Class<?>[0]));
            if (loading) status = "Loading " + text(field(selectedChannel, "label"), "music") + "...";
            ui.text(ui.fit(status, pw), px + 2, cy, Ui.DIM);
            cy += 14;

            @SuppressWarnings("unchecked")
            List<Object> tracks = (List<Object>) invoke(hub, null, "tracks", new Class<?>[]{channelType}, selectedChannel);
            if (tracks == null) tracks = Collections.emptyList();
            if (tracks.isEmpty()) {
                ui.card(px, cy, pw, 34, 8, false);
                ui.text(loading ? "Loading tracks..." : "No tracks yet. Search to load music.", px + 9, cy + 12, Ui.DIM);
                cy += 40;
            } else {
                int shown = Math.min(8, tracks.size());
                for (int i = 0; i < shown; i++) {
                    Object track = tracks.get(i);
                    ui.card(px, cy, pw, 32, 7, false);
                    ui.text(ui.fit(text(field(track, "title"), "Unknown track"), pw - 78), px + 8, cy + 6, Ui.TEXT);
                    ui.text(ui.fit(text(field(track, "artist"), "Unknown artist"), pw - 78), px + 8, cy + 18, Ui.DIM);
                    final Object selectedTrack = track;
                    if (ui.button("music:play:" + i, px + pw - 62, cy + 7, 54, 18, "Play", true)) {
                        invoke(hub, null, "play", new Class<?>[]{type(PLAYER + "$NativeTrack"), channelType}, selectedTrack, selectedChannel);
                        st.toast("Playing " + text(field(track, "title"), "track"), false);
                    }
                    cy += 36;
                }
            }

            boolean hasMore = Boolean.TRUE.equals(invoke(hub, null, "hasMore", new Class<?>[]{channelType}, selectedChannel));
            boolean loadingMore = Boolean.TRUE.equals(invoke(hub, null, "loadingMore", new Class<?>[]{channelType}, selectedChannel));
            if (hasMore && ui.button("music:more", px, cy, pw, 20, loadingMore ? "Loading..." : "Load more", false))
                invoke(hub, null, "loadMore", new Class<?>[]{channelType, Runnable.class}, selectedChannel, null);
            cy += 25;

            cy = ui.section("Playback", px, cy, pw);
            ui.card(px, cy, pw, 38, 8, false);
            ui.text("Volume", px + 8, cy + 6, Ui.DIM);
            int volume = Math.round(((Number) invoke(playerType, player, "volume", new Class<?>[0])).floatValue() * 100f);
            int nextVolume = ui.slider("music:volume", px + 8, cy + 20, pw - 16, volume, 0, 100);
            if (nextVolume != volume) invoke(playerType, player, "setVolume", new Class<?>[]{float.class}, nextVolume / 100f);
            cy += 44;
            ui.text("Playback and search use the existing Nebula audio engine.", px + 2, cy, Ui.dim(0.68f));
            cy += 14;
        } catch (ReflectiveOperationException | RuntimeException error) {
            ui.card(px, cy, pw, 46, 9, false);
            ui.text("Music Hub could not be loaded.", px + 9, cy + 9, Ui.TEXT);
            ui.text(ui.fit(error.getClass().getSimpleName() + ": " + text(error.getMessage(), "unavailable"), pw - 18), px + 9, cy + 25, Ui.DIM);
            cy += 52;
        }

        ui.endScroll(id, x, y, w, h, cy);
    }
}
