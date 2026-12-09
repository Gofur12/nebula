package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.visual.lyrics.LyricsMusicHub;
import dev.nebula.client.visual.lyrics.SpotifyPlaybackBridge;

/**
 * LyricsZymu-style player hub ported into Nebula's existing page slot.
 * The five-panel navigation and source separation follow PlayerScreen:
 * Lyrics, Spotify, YouTube Music, phone music, and Queue.
 */
public final class LyricsPage {
    private static int panelTab;
    private static final String[] TABS = {"Lyrics", "Spotify", "YT Music", "Musik HP", "Queue"};
    private static final String[] TAB_IDS = {"lyrics", "spotify", "ytmusic", "phone", "queue"};

    private LyricsPage() {}

    public static void render(Ui ui, UiState state, int x, int y, int w, int h) {
        int left = x + 4;
        int width = Math.max(120, w - 8);
        int top = y + 4;
        ui.card(left, top, width, h - 8, 10, false);

        ui.text("PLAYER HUB", left + 14, top + 10, Ui.TEXT);
        ui.text("LyricsZymu layout · Nebula player", left + 14, top + 25, Ui.DIM);

        int tabsY = top + 43;
        int gap = 4;
        int tabW = Math.max(42, (width - 28 - gap * 4) / 5);
        for (int i = 0; i < TABS.length; i++) {
            int tx = left + 12 + i * (tabW + gap);
            if (ui.button("lyrics.tab." + TAB_IDS[i], tx, tabsY, tabW, 23, TABS[i], panelTab == i)) {
                panelTab = i;
            }
        }

        int contentY = tabsY + 34;
        int contentH = Math.max(48, top + h - 20 - contentY);
        switch (panelTab) {
            case 0 -> drawLyrics(ui, left + 12, contentY, width - 24, contentH);
            case 1 -> drawSpotify(ui, state, left + 12, contentY, width - 24, contentH);
            case 2 -> drawYoutube(ui, left + 12, contentY, width - 24, contentH);
            case 3 -> drawPhone(ui, left + 12, contentY, width - 24, contentH);
            case 4 -> drawQueue(ui, left + 12, contentY, width - 24, contentH);
            default -> panelTab = 0;
        }
    }

    private static void drawLyrics(Ui ui, int x, int y, int w, int h) {
        ui.card(x, y, w, Math.min(94, h), 8, true);
        boolean hasTrack = SpotifyPlaybackBridge.hasCurrentTrack();
        String title = hasTrack ? SpotifyPlaybackBridge.currentTitle() : "Belum ada lagu diputar";
        String artist = hasTrack ? SpotifyPlaybackBridge.currentArtist() : "Pilih lagu dari Spotify atau YouTube Music";
        ui.text(ui.fit(title, w - 24), x + 12, y + 15, Ui.TEXT);
        ui.text(ui.fit(artist, w - 24), x + 12, y + 34, Ui.DIM);
        int by = y + 58;
        int bw = Math.min(74, Math.max(48, (w - 30) / 3));
        if (ui.button("lyrics.prev", x + 10, by, bw, 22, "Prev", false)) {
            SpotifyPlaybackBridge.controlPlayback("previous");
        }
        if (ui.button("lyrics.play", x + 16 + bw, by, bw, 22,
                SpotifyPlaybackBridge.currentPlaying() ? "Pause" : "Play", true)) {
            SpotifyPlaybackBridge.controlPlayback(SpotifyPlaybackBridge.currentPlaying() ? "pause" : "play");
        }
        if (ui.button("lyrics.next", x + 22 + bw * 2, by, bw, 22, "Next", false)) {
            SpotifyPlaybackBridge.controlPlayback("next");
        }
        int statusY = y + Math.min(112, h - 18);
        if (statusY > by + 22) ui.text(ui.fit(SpotifyPlaybackBridge.status(), w - 8), x + 4, statusY, Ui.DIM);
    }

    private static void drawSpotify(Ui ui, UiState state, int x, int y, int w, int h) {
        ui.text("SPOTIFY", x + 2, y + 2, Ui.TEXT);
        int rowY = y + 20;
        if (!SpotifyPlaybackBridge.connected()) {
            ui.text("Hubungkan akun Spotify untuk mencari dan mengontrol playback.", x + 2, rowY, Ui.DIM);
            if (ui.button("lyrics.spotify.login", x + 2, rowY + 22, Math.min(140, w - 4), 24, "Connect Spotify", true)) {
                SpotifyPlaybackBridge.login();
            }
            ui.text(ui.fit(SpotifyPlaybackBridge.status(), w - 8), x + 2, rowY + 56, Ui.DIM);
            return;
        }
        StringBuilder query = ui.textField("lyrics.spotify.query", x + 2, rowY, Math.max(70, w - 88), 24, "Cari lagu / artis");
        if (ui.button("lyrics.spotify.search", x + w - 80, rowY, 78, 24, "Search", true)
                && !query.toString().isBlank()) {
            SpotifyPlaybackBridge.searchTracks(query.toString());
        }
        int actionY = rowY + 31;
        if (ui.button("lyrics.spotify.devices", x + 2, actionY, 104, 22, "Refresh devices", false)) {
            SpotifyPlaybackBridge.refreshDevices();
        }
        if (ui.button("lyrics.spotify.playlists", x + 112, actionY, 96, 22, "Playlists", false)) {
            SpotifyPlaybackBridge.loadPlaylists();
        }
        ui.text(ui.fit(SpotifyPlaybackBridge.status(), w - 8), x + 2, actionY + 27, Ui.DIM);
        int listY = actionY + 47;
        int rowH = 31;
        int visible = Math.max(0, (y + h - listY) / rowH);
        var results = SpotifyPlaybackBridge.searchResults();
        for (int i = 0; i < Math.min(results.size(), visible); i++) {
            var track = results.get(i);
            int ry = listY + i * rowH;
            ui.card(x + 2, ry, w - 4, 27, 6, false);
            ui.text(ui.fit(track.title(), w - 100), x + 9, ry + 4, Ui.TEXT);
            ui.text(ui.fit(track.artist() + " · " + track.durationLabel(), w - 100), x + 9, ry + 16, Ui.DIM);
            if (ui.button("lyrics.spotify.track." + i, x + w - 62, ry + 3, 54, 21, "Play", true)) {
                SpotifyPlaybackBridge.playTrack(track);
            }
        }
    }

    private static void drawYoutube(Ui ui, int x, int y, int w, int h) {
        ui.text("YOUTUBE MUSIC", x + 2, y + 2, Ui.TEXT);
        int rowY = y + 20;
        StringBuilder query = ui.textField("lyrics.ytmusic.query", x + 2, rowY, Math.max(70, w - 88), 24, "Cari judul atau artis");
        if (ui.button("lyrics.ytmusic.search", x + w - 80, rowY, 78, 24, "Search", true)) {
            LyricsMusicHub.searchYoutube(query.toString());
        }
        ui.text(ui.fit(LyricsMusicHub.status(), w - 8), x + 2, rowY + 31, Ui.DIM);
        int listY = rowY + 49;
        int rowH = 32;
        int visible = Math.max(0, (y + h - listY) / rowH);
        var results = LyricsMusicHub.youtubeResults();
        for (int i = 0; i < Math.min(results.size(), visible); i++) {
            var track = results.get(i);
            int ry = listY + i * rowH;
            ui.card(x + 2, ry, w - 4, 28, 6, false);
            ui.text(ui.fit(track.title(), w - 18), x + 9, ry + 4, Ui.TEXT);
            ui.text(ui.fit(track.artist() + " · " + track.durationLabel(), w - 18), x + 9, ry + 16, Ui.DIM);
        }
        if (results.isEmpty() && !LyricsMusicHub.searching()) {
            ui.text("Hasil pencarian akan muncul di sini.", x + 2, listY + 5, Ui.DIM);
        }
    }

    private static void drawPhone(Ui ui, int x, int y, int w, int h) {
        ui.text("MUSIK HP", x + 2, y + 2, Ui.TEXT);
        ui.card(x + 2, y + 22, w - 4, 76, 8, false);
        ui.text("Pemutar musik perangkat", x + 12, y + 34, Ui.TEXT);
        ui.text("Kontrol media Android akan ditampilkan di panel ini.", x + 12, y + 53, Ui.DIM);
        ui.text("Status: menunggu koneksi media perangkat", x + 12, y + 72, Ui.DIM);
    }

    private static void drawQueue(Ui ui, int x, int y, int w, int h) {
        ui.text("QUEUE", x + 2, y + 2, Ui.TEXT);
        ui.card(x + 2, y + 22, w - 4, Math.min(72, Math.max(42, h - 24)), 8, false);
        ui.text("Antrean pemutaran", x + 12, y + 34, Ui.TEXT);
        ui.text("Queue akan mengikuti daftar lagu dari player aktif.", x + 12, y + 53, Ui.DIM);
    }
}
