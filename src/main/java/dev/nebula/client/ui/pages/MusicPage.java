package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.NativeMusicHub;
import java.util.List;

/** Music workspace rendered with the same Nebula Client UI, theme, glass and controls. */
public final class MusicPage {
    private MusicPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        NativeMusicHub.Channel[] channels = NativeMusicHub.Channel.values();
        int selected = Math.max(0, Math.min(channels.length - 1, st.musicChannel));
        NativeMusicHub.Channel channel = channels[selected];
        NativeMusicHub.ensureInitial(channel, null);

        String id = "scroll:nebula-music";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;

        NativeAudioPlayer player = NativeAudioPlayer.get();
        NativeAudioPlayer.NativeTrack active = player.activeTrack();

        ui.card(px, cy, pw, 60, 10, true);
        ui.text("NEBULA MUSIC", px + 10, cy + 8, Ui.TEXT);
        ui.text("Music, playlists and lyrics in the Nebula design system.", px + 10, cy + 23, Ui.DIM);
        String now = active == null ? "Nothing is playing" : active.title + "  ·  " + active.artist;
        ui.text(ui.fit(now, pw - 20), px + 10, cy + 40, Ui.dim(0.82f));
        cy += 68;

        cy = ui.section("Now playing", px, cy, pw);
        ui.card(px, cy, pw, 54, 9, false);
        ui.text(active == null ? "No active track" : ui.fit(active.title, pw - 20), px + 9, cy + 8, Ui.TEXT);
        ui.text(active == null ? "Choose a track below" : ui.fit(active.artist, pw - 20), px + 9, cy + 22, Ui.DIM);
        int third = (pw - 28) / 3;
        if (ui.button("music:previous", px + 8, cy + 34, third, 16, "Previous", false)) player.previous();
        if (ui.button("music:playpause", px + 10 + third, cy + 34, third, 16,
                player.isPlaying() ? "Pause" : "Play", true)) player.playPause();
        if (ui.button("music:next", px + 12 + third * 2, cy + 34, third, 16, "Next", false)) player.next();
        cy += 62;

        cy = ui.section("Library", px, cy, pw);
        int tabGap = 4;
        int tabW = (pw - tabGap * (channels.length - 1)) / channels.length;
        for (int i = 0; i < channels.length; i++) {
            final int index = i;
            if (ui.button("music:channel:" + i, px + i * (tabW + tabGap), cy, tabW, 18,
                    channels[i].label, selected == i)) {
                st.musicChannel = index;
                st.musicSearch = "";
                NativeMusicHub.ensureInitial(channels[index], null);
            }
        }
        cy += 24;

        StringBuilder query = ui.textField("music:search", px, cy, pw - 58, 20, "Search music...");
        if (query.length() > 0) st.musicSearch = query.toString();
        if (ui.button("music:search:go", px + pw - 54, cy, 54, 20, "Search", true)) {
            st.musicSearch = query.toString().trim();
            NativeMusicHub.search(channel, st.musicSearch, null);
        }
        cy += 26;

        String status = NativeMusicHub.status();
        if (NativeMusicHub.loading()) status = "Loading " + channel.label + "...";
        ui.text(ui.fit(status == null || status.isBlank() ? "Browse music" : status, pw), px + 2, cy, Ui.DIM);
        cy += 14;

        List<NativeAudioPlayer.NativeTrack> tracks = NativeMusicHub.tracks(channel);
        if (tracks.isEmpty()) {
            ui.card(px, cy, pw, 34, 8, false);
            ui.text(NativeMusicHub.loading() ? "Loading tracks..." : "No tracks yet. Search to load music.", px + 9, cy + 12, Ui.DIM);
            cy += 40;
        } else {
            int shown = Math.min(8, tracks.size());
            for (int i = 0; i < shown; i++) {
                NativeAudioPlayer.NativeTrack track = tracks.get(i);
                ui.card(px, cy, pw, 32, 7, false);
                ui.text(ui.fit(track.title, pw - 78), px + 8, cy + 6, Ui.TEXT);
                ui.text(ui.fit(track.artist, pw - 78), px + 8, cy + 18, Ui.DIM);
                if (ui.button("music:play:" + i, px + pw - 62, cy + 7, 54, 18, "Play", true)) {
                    NativeMusicHub.play(track, channel);
                    st.toast("Playing " + track.title, false);
                }
                cy += 36;
            }
        }

        if (NativeMusicHub.hasMore(channel) && ui.button("music:more", px, cy, pw, 20,
                NativeMusicHub.loadingMore(channel) ? "Loading..." : "Load more", false)) {
            NativeMusicHub.loadMore(channel, null);
        }
        cy += 25;

        cy = ui.section("Playback", px, cy, pw);
        ui.card(px, cy, pw, 38, 8, false);
        ui.text("Volume", px + 8, cy + 6, Ui.DIM);
        int volume = Math.round(player.volume() * 100f);
        int nextVolume = ui.slider("music:volume", px + 8, cy + 20, pw - 16, volume, 0, 100);
        if (nextVolume != volume) player.setVolume(nextVolume / 100f);
        cy += 44;

        ui.text("Playback and search use the existing Nebula audio engine.", px + 2, cy, Ui.dim(0.68f));
        cy += 14;
        ui.endScroll(id, x, y, w, h, cy);
    }
}
