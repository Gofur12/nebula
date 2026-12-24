package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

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
            if (ui.button("music:open-playlists", px, cy, pw, 20, "Open Playlist Manager", false))
                st.page = dev.nebula.client.ui.Page.PLAYLISTS;
            cy += 25;

            if (ui.button("music:open-lyrics", px, cy, pw, 20, "Open Lyrics Hub", true))
                st.page = dev.nebula.client.ui.Page.LYRICS;
            cy += 25;

            cy = ui.section("Playback", px, cy, pw);
            ui.card(px, cy, pw, 38, 8, false);
            ui.text("Volume", px + 8, cy + 6, Ui.DIM);
            int volume = Math.round(((Number) invoke(playerType, player, "volume", new Class<?>[0])).floatValue() * 100f);
            int nextVolume = ui.slider("music:volume", px + 8, cy + 20, pw - 16, volume, 0, 100);
            if (nextVolume != volume) invoke(playerType, player, "setVolume", new Class<?>[]{float.class}, nextVolume / 100f);
            cy += 44;

            boolean muted = Boolean.TRUE.equals(invoke(playerType, player, "muted", new Class<?>[0]));
            boolean shuffle = Boolean.TRUE.equals(invoke(playerType, player, "shuffle", new Class<?>[0]));
            int repeat = ((Number) invoke(playerType, player, "repeatMode", new Class<?>[0])).intValue();
            int controlGap = 4;
            int controlW = Math.max(1, (pw - controlGap * 2) / 3);
            if (ui.button("music:mute", px, cy, controlW, 19, muted ? "Unmute" : "Mute", muted))
                invoke(playerType, player, "toggleMute", new Class<?>[0]);
            if (ui.button("music:shuffle", px + controlW + controlGap, cy, controlW, 19, shuffle ? "Shuffle On" : "Shuffle", shuffle))
                invoke(playerType, player, "toggleShuffle", new Class<?>[0]);
            String repeatLabel = repeat == 1 ? "Repeat One" : repeat == 2 ? "Repeat All" : "Repeat Off";
            if (ui.button("music:repeat", px + (controlW + controlGap) * 2, cy, controlW, 19, repeatLabel, repeat != 0))
                invoke(playerType, player, "cycleRepeatMode", new Class<?>[0]);
            cy += 25;

            cy = ui.section("Queue", px, cy, pw);
            @SuppressWarnings("unchecked")
            List<Object> queue = (List<Object>) invoke(playerType, player, "queue", new Class<?>[0]);
            int queueIndex = ((Number) invoke(playerType, player, "queueIndex", new Class<?>[0])).intValue();
            if (queue == null || queue.isEmpty()) {
                ui.card(px, cy, pw, 30, 7, false);
                ui.text("Queue is empty. Play a track to start.", px + 8, cy + 10, Ui.DIM);
                cy += 36;
            } else {
                int queueShown = Math.min(5, queue.size());
                for (int i = 0; i < queueShown; i++) {
                    Object queued = queue.get(i);
                    boolean current = i == queueIndex;
                    ui.card(px, cy, pw, 30, 7, current);
                    ui.text(ui.fit(text(field(queued, "title"), "Unknown track"), pw - 76), px + 8, cy + 5, current ? Ui.TEXT : Ui.DIM);
                    ui.text(ui.fit(text(field(queued, "artist"), ""), pw - 76), px + 8, cy + 17, Ui.DIM);
                    final int queueItem = i;
                    if (ui.button("music:queue:play:" + i, px + pw - 64, cy + 6, 28, 18, "Play", false))
                        invoke(playerType, player, "playQueueIndex", new Class<?>[]{int.class}, queueItem);
                    if (ui.button("music:queue:remove:" + i, px + pw - 32, cy + 6, 26, 18, "×", false))
                        invoke(playerType, player, "removeQueueIndex", new Class<?>[]{int.class}, queueItem);
                    cy += 34;
                }
                if (queue.size() > queueShown)
                    ui.text("+" + (queue.size() - queueShown) + " more queued tracks", px + 3, cy, Ui.DIM);
                cy += queue.size() > queueShown ? 14 : 0;
                if (ui.button("music:queue:clear", px, cy, pw, 19, "Clear Queue", false))
                    invoke(playerType, player, "clearQueue", new Class<?>[0]);
                cy += 24;
            }
            ui.text("Playback and queue use the existing Nebula audio engine.", px + 2, cy, Ui.dim(0.68f));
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
