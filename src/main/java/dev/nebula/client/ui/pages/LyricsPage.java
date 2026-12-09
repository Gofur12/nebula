package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.visual.lyrics.LyricsMusicHub;
import dev.nebula.client.visual.lyrics.AndroidYoutubePlayer;
import dev.nebula.client.visual.lyrics.SpotifyPlaybackBridge;
import dev.nebula.client.visual.lyrics.LyricsMobileBridge;
import dev.nebula.client.visual.lyrics.LyricsTrack;

/**
 * LyricsZymu-style player hub ported into Nebula's existing page slot.
 * The five-panel navigation and source separation follow PlayerScreen:
 * Lyrics, Spotify, YouTube Music, phone music, and Queue.
 */
public final class LyricsPage {
    private static int panelTab;
    private static LyricsMobileBridge mobileBridge;

    private static LyricsMobileBridge mobileBridge() {
        if (mobileBridge == null) {
            synchronized (LyricsPage.class) {
                if (mobileBridge == null) {
                    LyricsMobileBridge bridge = new LyricsMobileBridge();
                    bridge.start();
                    mobileBridge = bridge;
                }
            }
        }
        return mobileBridge;
    }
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
        int actionW = Math.max(62, (w - 10) / 3);
        if (ui.button("lyrics.spotify.devices", x + 2, actionY, actionW, 22, "Devices", false)) SpotifyPlaybackBridge.refreshDevices();
        if (ui.button("lyrics.spotify.playlists", x + 6 + actionW, actionY, actionW, 22, "Playlists", false)) SpotifyPlaybackBridge.loadPlaylists();
        if (ui.button("lyrics.spotify.recent", x + 10 + actionW * 2, actionY, actionW, 22, "Recently played", false)) SpotifyPlaybackBridge.loadRecentlyPlayed();
        int deviceY = actionY + 27;
        var devices = SpotifyPlaybackBridge.devices();
        int deviceX = x + 2;
        for (int i = 0; i < devices.size() && i < 3; i++) {
            var device = devices.get(i);
            int chipW = Math.max(58, (w - 8) / Math.min(3, devices.size()));
            if (ui.button("lyrics.spotify.device." + i, deviceX, deviceY, chipW, 20, ui.fit(device.name(), chipW - 8), device.id().equals(SpotifyPlaybackBridge.selectedDeviceId()))) SpotifyPlaybackBridge.selectDevice(device);
            deviceX += chipW + 3;
        }
        ui.text(ui.fit(SpotifyPlaybackBridge.status(), w - 8), x + 2, deviceY + 25, Ui.DIM);
        int listY = deviceY + 43;
        int rowH = 31;
        int visible = Math.max(0, (y + h - listY) / rowH);
        var results = SpotifyPlaybackBridge.searchResults();
        if ("playlists".equals(SpotifyPlaybackBridge.collectionMode())) {
            var playlists = SpotifyPlaybackBridge.playlists();
            for (int i = 0; i < Math.min(playlists.size(), visible); i++) {
                var playlist = playlists.get(i);
                int ry = listY + i * rowH;
                ui.card(x + 2, ry, w - 4, 27, 6, false);
                ui.text(ui.fit(playlist.name() + " · " + playlist.trackCount() + " lagu", w - 90), x + 9, ry + 8, Ui.TEXT);
                if (ui.button("lyrics.spotify.playlist." + i, x + w - 82, ry + 3, 74, 21, "Play", true)) SpotifyPlaybackBridge.playPlaylist(playlist);
            }
        } else {
            if ("library".equals(SpotifyPlaybackBridge.collectionMode())) results = SpotifyPlaybackBridge.libraryTracks();
            if ("playlist".equals(SpotifyPlaybackBridge.collectionMode())) results = SpotifyPlaybackBridge.playlistTracks();
            for (int i = 0; i < Math.min(results.size(), visible); i++) {
                var track = results.get(i);
                int ry = listY + i * rowH;
                ui.card(x + 2, ry, w - 4, 27, 6, false);
                ui.text(ui.fit(track.title(), w - 116), x + 9, ry + 4, Ui.TEXT);
                ui.text(ui.fit(track.artist() + " · " + track.durationLabel(), w - 116), x + 9, ry + 16, Ui.DIM);
                if (ui.button("lyrics.spotify.track." + i, x + w - 108, ry + 3, 48, 21, "Play", true)) SpotifyPlaybackBridge.playTrack(track);
                if (ui.button("lyrics.spotify.queue." + i, x + w - 56, ry + 3, 48, 21, "+Queue", false)) SpotifyPlaybackBridge.enqueueTrack(track);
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
            ui.text(ui.fit(track.title(), w - 116), x + 9, ry + 4, Ui.TEXT);
            ui.text(ui.fit(track.artist() + " · " + track.durationLabel(), w - 116), x + 9, ry + 16, Ui.DIM);
            if (ui.button("lyrics.ytmusic.play." + i, x + w - 108, ry + 3, 48, 21, "Play", true)) AndroidYoutubePlayer.play(track);
            if (ui.button("lyrics.ytmusic.queue." + i, x + w - 56, ry + 3, 48, 21, "+Queue", false)) AndroidYoutubePlayer.enqueue(track);
        }
        if (results.isEmpty() && !LyricsMusicHub.searching()) {
            ui.text("Hasil pencarian akan muncul di sini.", x + 2, listY + 5, Ui.DIM);
        }
    }

    private static void drawPhone(Ui ui, int x, int y, int w, int h) {
        ui.text("MUSIK HP", x + 2, y + 2, Ui.TEXT);
        LyricsMobileBridge bridge = mobileBridge();
        LyricsTrack track = bridge.latest();
        ui.card(x + 2, y + 22, w - 4, 82, 8, false);
        ui.text("Android / aplikasi musik eksternal", x + 12, y + 33, Ui.TEXT);
        ui.text(ui.fit(track == null ? "Menunggu data pemutar HP…" : track.title(), w - 24), x + 12, y + 51, Ui.TEXT);
        ui.text(ui.fit(track == null ? "Bridge belum menerima lagu" : track.artist() + " · " + track.source(), w - 24), x + 12, y + 68, Ui.DIM);
        ui.text(ui.fit(track == null ? "Atur sumber di config/nebulaclient/mobile_bridge.json" : (track.playing() ? "Playing" : "Paused"), w - 24), x + 12, y + 84, Ui.DIM);

        int by = y + 112;
        int bw = Math.max(54, (w - 14) / 3);
        if (ui.button("lyrics.phone.prev", x + 2, by, bw, 23, "Previous", false)) bridge.previous();
        if (ui.button("lyrics.phone.play", x + 6 + bw, by, bw, 23, "Play / Pause", true)) bridge.playPause();
        if (ui.button("lyrics.phone.next", x + 10 + bw * 2, by, bw, 23, "Next", false)) bridge.next();
        if (ui.button("lyrics.phone.repeat", x + 2, by + 29, Math.min(120, w - 4), 22, "Repeat " + bridge.repeatMode(), false)) {
            bridge.cycleRepeatMode();
        }

        int historyY = by + 59;
        ui.text("RECENTLY PLAYED", x + 2, historyY, Ui.TEXT);
        var history = bridge.history();
        int rowH = 17;
        int visible = Math.max(0, (y + h - historyY - 18) / rowH);
        for (int i = 0; i < Math.min(history.size(), visible); i++) {
            var item = history.get(i);
            ui.text(ui.fit((i + 1) + ". " + item.title() + " · " + item.artist(), w - 12),
                    x + 4, historyY + 17 + i * rowH, Ui.DIM);
        }
    }

    private static void drawQueue(Ui ui, int x, int y, int w, int h) {
        ui.text("QUEUE", x + 2, y + 2, Ui.TEXT);
        int nativeY = y + 20;
        ui.text("YouTube · " + AndroidYoutubePlayer.queueSize() + " lagu", x + 2, nativeY, Ui.TEXT);
        if (ui.button("lyrics.queue.yt.shuffle", x + 2, nativeY + 17, 82, 21, AndroidYoutubePlayer.shuffleEnabled() ? "Shuffle ON" : "Shuffle", false)) AndroidYoutubePlayer.toggleShuffle();
        if (ui.button("lyrics.queue.yt.repeat", x + 88, nativeY + 17, 82, 21, "Repeat " + AndroidYoutubePlayer.repeatMode(), false)) AndroidYoutubePlayer.cycleRepeatMode();
        if (ui.button("lyrics.queue.yt.clear", x + 174, nativeY + 17, 58, 21, "Clear", false)) AndroidYoutubePlayer.clearQueue();
        var preview = AndroidYoutubePlayer.queuePreview();
        for (int i = 0; i < preview.size(); i++) ui.text(ui.fit((i + 1) + ". " + preview.get(i), w - 12), x + 4, nativeY + 44 + i * 15, Ui.DIM);
        int rowY = nativeY + 94;
        if (!SpotifyPlaybackBridge.connected()) {
            ui.text("Hubungkan Spotify untuk mengatur antrean.", x + 2, rowY, Ui.DIM);
            return;
        }
        if (ui.button("lyrics.queue.refresh", x + 2, rowY, 112, 22, "Load recent", true)) SpotifyPlaybackBridge.loadRecentlyPlayed();
        if (ui.button("lyrics.queue.saved", x + 120, rowY, 112, 22, "Liked Songs", false)) SpotifyPlaybackBridge.loadSavedTracks();
        ui.text("Gunakan +Queue pada lagu untuk memasukkannya ke antrean Spotify.", x + 2, rowY + 29, Ui.DIM);
        var tracks = SpotifyPlaybackBridge.libraryTracks();
        int listY = rowY + 48;
        int rowH = 31;
        int visible = Math.max(0, (y + h - listY) / rowH);
        for (int i = 0; i < Math.min(tracks.size(), visible); i++) {
            var track = tracks.get(i);
            int ry = listY + i * rowH;
            ui.card(x + 2, ry, w - 4, 27, 6, false);
            ui.text(ui.fit(track.title() + " · " + track.artist(), w - 72), x + 9, ry + 8, Ui.TEXT);
            if (ui.button("lyrics.queue.add." + i, x + w - 62, ry + 3, 54, 21, "+Queue", true)) SpotifyPlaybackBridge.enqueueTrack(track);
        }
        if (tracks.isEmpty()) ui.text(ui.fit(SpotifyPlaybackBridge.status(), w - 8), x + 2, listY + 5, Ui.DIM);
    }
}
