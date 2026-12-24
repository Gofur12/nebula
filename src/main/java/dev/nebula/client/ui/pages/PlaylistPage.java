package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/** Nebula-native playlist manager backed by the existing persistent music library. */
public final class PlaylistPage {
    private static final String MANAGER = "dev.nebulamusicmusic.media.PlaylistManager";

    private PlaylistPage() {}

    private static Object call(Class<?> owner, Object target, String name, Class<?>[] signature, Object... args)
            throws ReflectiveOperationException {
        return owner.getMethod(name, signature).invoke(target, args);
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        Field f = target.getClass().getField(name);
        return f.get(target);
    }

    private static String value(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:nebula-playlists";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = Math.max(80, w - 14);
        int cy = top + 2;

        try {
            Class<?> type = Class.forName(MANAGER);
            Object manager = call(type, null, "get", new Class<?>[0]);

            ui.card(px, cy, pw, 48, 9, true);
            ui.text("NEBULA PLAYLISTS", px + 9, cy + 8, Ui.TEXT);
            ui.text("Manage saved collections with the shared Nebula interface.", px + 9, cy + 24, Ui.DIM);
            cy += 56;

            StringBuilder name = ui.textField("playlist:new:name", px, cy, Math.max(20, pw - 66), 20, "New playlist name");
            if (name.length() > 0) st.playlistName = name.toString();
            if (ui.button("playlist:create", px + pw - 60, cy, 60, 20, "Create", true)) {
                String clean = st.playlistName == null ? "" : st.playlistName.trim();
                if (!clean.isEmpty()) {
                    call(type, manager, "createPlaylist", new Class<?>[]{String.class}, clean);
                    st.playlistName = "";
                    st.toast("Playlist created", false);
                } else {
                    st.toast("Enter a playlist name first", true);
                }
            }
            cy += 27;

            @SuppressWarnings("unchecked")
            List<Object> playlists = (List<Object>) call(type, manager, "playlists", new Class<?>[0]);
            if (playlists == null) playlists = Collections.emptyList();
            String selectedId = value(call(type, manager, "selectedPlaylistId", new Class<?>[0]));

            cy = ui.section("Your playlists", px, cy, pw);
            if (playlists.isEmpty()) {
                ui.card(px, cy, pw, 34, 8, false);
                ui.text("No playlists yet. Create one above.", px + 9, cy + 12, Ui.DIM);
                cy += 40;
            } else {
                for (int i = 0; i < playlists.size(); i++) {
                    Object playlist = playlists.get(i);
                    String playlistId = value(field(playlist, "id"));
                    String playlistName = value(field(playlist, "name"));
                    @SuppressWarnings("unchecked")
                    List<Object> tracks = (List<Object>) field(playlist, "tracks");
                    int count = tracks == null ? 0 : tracks.size();
                    boolean selected = playlistId.equals(selectedId);
                    ui.card(px, cy, pw, 36, 8, selected);
                    ui.text(ui.fit(playlistName, pw - 90), px + 8, cy + 6, selected ? Ui.TEXT : Ui.DIM);
                    ui.text(count + (count == 1 ? " track" : " tracks"), px + 8, cy + 20, Ui.DIM);
                    final String targetId = playlistId;
                    if (ui.button("playlist:select:" + i, px + pw - 82, cy + 8, 36, 19, "Open", selected))
                        call(type, manager, "selectPlaylist", new Class<?>[]{String.class}, targetId);
                    if (ui.button("playlist:delete:" + i, px + pw - 42, cy + 8, 34, 19, "Del", false)) {
                        if (st.confirm("playlist:delete:" + targetId)) {
                            call(type, manager, "deletePlaylist", new Class<?>[]{String.class}, targetId);
                            st.toast("Playlist deleted", false);
                        } else st.toast("Press Del again to confirm", false);
                    }
                    cy += 40;
                }
            }

            Object selected = call(type, manager, "selectedPlaylist", new Class<?>[0]);
            if (selected != null) {
                String selectedName = value(field(selected, "name"));
                String selectedPlaylistId = value(field(selected, "id"));
                @SuppressWarnings("unchecked")
                List<Object> tracks = (List<Object>) field(selected, "tracks");
                if (tracks == null) tracks = Collections.emptyList();

                cy = ui.section("Selected: " + ui.fit(selectedName, pw - 70), px, cy, pw);
                int actionGap = 4;
                int actionW = Math.max(1, (pw - actionGap) / 2);
                if (ui.button("playlist:add-current", px, cy, actionW, 20, "Add Current Track", true)) {
                    boolean added = Boolean.TRUE.equals(call(type, manager, "addCurrentTrack", new Class<?>[]{String.class}, selectedPlaylistId));
                    st.toast(added ? "Track added to playlist" : "No current track to add", !added);
                }
                if (ui.button("playlist:play-all", px + actionW + actionGap, cy, actionW, 20, "Play Playlist", false) && !tracks.isEmpty())
                    call(type, manager, "playPlaylist", new Class<?>[]{String.class, int.class}, selectedPlaylistId, 0);
                cy += 26;

                if (tracks.isEmpty()) {
                    ui.card(px, cy, pw, 30, 7, false);
                    ui.text("This playlist is empty.", px + 8, cy + 10, Ui.DIM);
                    cy += 36;
                } else {
                    int shown = Math.min(12, tracks.size());
                    for (int i = 0; i < shown; i++) {
                        Object track = tracks.get(i);
                        ui.card(px, cy, pw, 28, 7, false);
                        ui.text(ui.fit(value(field(track, "title")), pw - 46), px + 8, cy + 4, Ui.TEXT);
                        ui.text(ui.fit(value(field(track, "artist")), pw - 46), px + 8, cy + 16, Ui.DIM);
                        final int trackIndex = i;
                        if (ui.button("playlist:remove-track:" + i, px + pw - 34, cy + 5, 26, 18, "×", false))
                            call(type, manager, "removeTrack", new Class<?>[]{String.class, int.class}, selectedPlaylistId, trackIndex);
                        cy += 32;
                    }
                    if (tracks.size() > shown) {
                        ui.text("+" + (tracks.size() - shown) + " more tracks", px + 3, cy, Ui.DIM);
                        cy += 14;
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            ui.card(px, cy, pw, 42, 8, false);
            ui.text("Playlist manager unavailable.", px + 8, cy + 8, Ui.TEXT);
            ui.text(ui.fit(error.getClass().getSimpleName() + ": " + String.valueOf(error.getMessage()), pw - 16), px + 8, cy + 23, Ui.DIM);
            cy += 48;
        }

        ui.endScroll(id, x, y, w, h, cy);
    }
}
