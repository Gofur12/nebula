package dev.nebula.client.ui.pages;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.visual.lyrics.AndroidYoutubePlayer;
import dev.nebula.client.visual.lyrics.LyricLine;
import dev.nebula.client.visual.lyrics.LyricsDocument;
import dev.nebula.client.visual.lyrics.LyricsFetchState;
import dev.nebula.client.visual.lyrics.LyricsLookupResult;
import dev.nebula.client.visual.lyrics.LyricsMusicHub;
import dev.nebula.client.visual.lyrics.LyricsText;
import dev.nebula.client.visual.lyrics.LyricsTrack;
import dev.nebula.client.visual.lyrics.SpotifyPlaybackBridge;
import dev.nebula.client.visual.lyrics.ZymuPlaylistStore;

import java.util.List;
import java.util.Locale;

/** Rebuilt music-first Lyrics Hub. Playback services and lyric lookup remain independent backends. */
public final class LyricsPage {
    private enum Tab { NOW_PLAYING, SPOTIFY, YOUTUBE }
    private static Tab tab = Tab.NOW_PLAYING;
    private static boolean showPlaylist = false;

    private LyricsPage() {}

    public static void render(Ui ui, UiState state, int x, int y, int w, int h) {
        String scrollId = "scroll:lyrics-hub";
        int cy = ui.beginScroll(scrollId, x, y, w, h) + 2;
        int px = x + 4;
        int pw = w - 14;

        if (SpotifyPlaybackBridge.connected()) SpotifyPlaybackBridge.refreshPlaybackState();
        LyricsTrack track = currentTrack();
        LyricsLookupResult previous = NebulaClient.lyricsLookup().latest();
        if (track == null) {
            if (previous != null && !previous.trackKey().isEmpty()) NebulaClient.lyricsLookup().clear();
        } else {
            NebulaClient.lyricsLookup().request(track);
        }
        LyricsLookupResult lookup = NebulaClient.lyricsLookup().latest();

        // Compact navigation: the player/lyrics remain the primary destination.
        int gap = 4;
        int tabWidth = (pw - gap * 2) / 3;
        String[] labels = {"Now Playing", "Spotify", "YouTube Music"};
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            int bx = px + i * (tabWidth + gap);
            if (ui.button("lyrics-hub:tab:" + tabs[i].name(), bx, cy, tabWidth, 25,
                    labels[i], tab == tabs[i])) tab = tabs[i];
        }
        cy += 33;

        if (tab == Tab.NOW_PLAYING) {
            cy = renderNowPlaying(ui, px, cy, pw, track, lookup);
        } else if (tab == Tab.SPOTIFY) {
            cy = renderSpotify(ui, px, cy, pw);
        } else {
            cy = renderYoutube(ui, px, cy, pw);
        }

        cy += 8;
        boolean hud = ui.cfg.moduleStates.getOrDefault("lyrics_hud", true);
        ui.card(px, cy, pw, 30, 8, hud);
        ui.text("In-game Lyrics HUD", px + 9, cy + 10, Ui.TEXT);
        boolean nextHud = ui.toggle("lyrics-hub:hud", px + pw - 30, cy + 7, hud);
        if (nextHud != hud) {
            ui.cfg.moduleStates.put("lyrics_hud", nextHud);
            if (ui.cfg.autoSave) NebulaConfig.save();
        }
        cy += 38;
        ui.endScroll(scrollId, x, y, w, h, cy);
    }

    private static int renderNowPlaying(Ui ui, int x, int y, int w,
                                        LyricsTrack track, LyricsLookupResult lookup) {
        ui.card(x, y, w, 112, 12, track != null);
        ui.text("NOW PLAYING", x + 11, y + 9, Ui.DIM);
        if (track == null) {
            ui.text("Nothing playing right now", x + 11, y + 35, Ui.TEXT);
            ui.text("Choose Spotify or YouTube Music to start.", x + 11, y + 54, Ui.DIM);
            ui.text("Your synced lyrics will appear here.", x + 11, y + 72, Ui.DIM);
            return y + 121;
        }

        String title = track.title().isBlank() ? "Unknown track" : track.title();
        String artist = track.artist().isBlank() ? "Unknown artist" : track.artist();
        ui.text(ui.fit(title, w - 22), x + 11, y + 29, Ui.TEXT);
        ui.text(ui.fit(artist + "  ·  " + track.source(), w - 22), x + 11, y + 46, Ui.DIM);
        long duration = track.durationMs();
        long position = Math.min(duration > 0 ? duration : Long.MAX_VALUE, track.positionNowMs());
        String time = formatTime(position) + (duration > 0 ? " / " + formatTime(duration) : "");
        ui.text(time, x + 11, y + 65, Ui.DIM);
        int barX = x + 11, barY = y + 82, barW = w - 22;
        ui.card(barX, barY, barW, 4, 2, false);
        if (duration > 0) ui.card(barX, barY, Math.max(2, (int) (barW * (double) position / duration)), 4, 2, true);

        int gap = 6, bw = (w - 22 - gap * 2) / 3, by = y + 91;
        String source = track.source().toLowerCase(Locale.ROOT);
        if (ui.button("lyrics-hub:previous", x + 11, by, bw, 22, "|◀", true)) control(source, "previous", track.playing());
        if (ui.button("lyrics-hub:toggle", x + 11 + bw + gap, by, bw, 22,
                track.playing() ? "Ⅱ" : "▶", true)) control(source, track.playing() ? "pause" : "resume", track.playing());
        if (ui.button("lyrics-hub:next", x + 11 + (bw + gap) * 2, by, bw, 22, "▶|", true)) control(source, "next", track.playing());
        y += 122;

        y = ui.section("Lyrics", x, y, w);
        if (lookup == null || !lookup.trackKey().equals(track.identityKey())
                || lookup.state() == LyricsFetchState.SEARCHING) {
            ui.card(x, y, w, 56, 9, false);
            ui.text("Finding synchronized lyrics…", x + 10, y + 10, Ui.TEXT);
            ui.text("Matching the current song with lyric providers.", x + 10, y + 29, Ui.DIM);
            return y + 64;
        }
        if (lookup.state() == LyricsFetchState.NOT_FOUND || lookup.state() == LyricsFetchState.ERROR
                || lookup.document() == null || lookup.document().isEmpty()) {
            ui.card(x, y, w, 58, 9, false);
            ui.text(lookup.state() == LyricsFetchState.ERROR ? "Lyrics service unavailable" : "Lyrics not found", x + 10, y + 10, Ui.TEXT);
            ui.text(ui.fit(lookup.message(), w - 20), x + 10, y + 29, Ui.DIM);
            if (ui.button("lyrics-hub:retry", x, y + 64, w, 23, "Search again", true)) {
                NebulaClient.lyricsLookup().retry(track);
            }
            return y + 94;
        }

        LyricsDocument document = lookup.document();
        if (document.synchronizedLyrics()) {
            ui.chip((document.wordSynchronized() ? "WORD SYNC" : "SYNCED") + "  ·  " + document.source(), x + 2, y, true);
            y += 25;
            int active = document.activeIndex(track.positionNowMs());
            List<LyricLine> lines = document.window(track.positionNowMs(), 3, 5);
            for (LyricLine line : lines) {
                boolean selected = active >= 0 && line == document.activeLine(track.positionNowMs());
                ui.card(x, y, w, selected ? 38 : 31, 8, selected);
                String lyric = LyricsText.display(line.text());
                ui.text(ui.fit(lyric, w - 20), x + 10, y + (selected ? 13 : 10), selected ? Ui.TEXT : Ui.DIM);
                y += selected ? 42 : 35;
            }
        } else {
            ui.chip("PLAIN LYRICS  ·  " + document.source(), x + 2, y, false);
            y += 25;
            for (LyricLine line : document.lines()) {
                y = ui.paragraph(LyricsText.display(line.text()), x + 7, y, w - 14, Ui.TEXT) + 5;
            }
        }
        return y + 8;
    }

    private static int renderSpotify(Ui ui, int x, int y, int w) {
        ui.card(x, y, w, 55, 9, SpotifyPlaybackBridge.connected());
        ui.text("SPOTIFY", x + 10, y + 8, Ui.DIM);
        ui.text(ui.fit(SpotifyPlaybackBridge.connected() ? "Connected to your account" : "Connect your Spotify account", w - 20),
                x + 10, y + 27, Ui.TEXT);
        y += 63;
        if (!SpotifyPlaybackBridge.connected()) {
            StringBuilder clientId = ui.textField("lyrics-hub:spotify-client-id", x, y, w - 82, 27, "Spotify Client ID");
            if (clientId.isEmpty() && !SpotifyPlaybackBridge.clientId().isBlank()) clientId.append(SpotifyPlaybackBridge.clientId());
            if (ui.button("lyrics-hub:spotify-connect", x + w - 76, y, 76, 27,
                    SpotifyPlaybackBridge.busy() ? "Wait…" : "Connect", !SpotifyPlaybackBridge.busy())) {
                SpotifyPlaybackBridge.setClientId(clientId.toString());
                SpotifyPlaybackBridge.login();
            }
            y += 33;
            if (!SpotifyPlaybackBridge.status().isBlank())
                y = ui.paragraph(SpotifyPlaybackBridge.status(), x + 2, y, w - 4, Ui.DIM) + 3;
            StringBuilder callback = ui.textField("lyrics-hub:spotify-callback", x, y, w - 112, 26,
                    "Paste Spotify callback URL");
            if (ui.button("lyrics-hub:spotify-callback-submit", x + w - 106, y, 106, 26,
                    "Use callback", !SpotifyPlaybackBridge.busy()))
                SpotifyPlaybackBridge.completeFromCallbackUrl(callback.toString());
            y += 32;
        } else {
            String status = SpotifyPlaybackBridge.status();
            if (!status.isBlank()) {
                y = ui.paragraph(status, x + 2, y, w - 4, Ui.DIM) + 5;
            }
            int half = (w - 6) / 2;
            if (ui.button("lyrics-hub:spotify-devices", x, y, half, 24, "Devices", !SpotifyPlaybackBridge.busy()))
                SpotifyPlaybackBridge.refreshDevices();
            if (ui.button("lyrics-hub:spotify-refresh", x + half + 6, y, half, 24, "Refresh", !SpotifyPlaybackBridge.busy()))
                SpotifyPlaybackBridge.refreshPlaybackState();
            y += 29;
            int libraryHalf = (w - 6) / 2;
            if (ui.button("lyrics-hub:spotify-liked", x, y, libraryHalf, 23, "Liked Songs", !SpotifyPlaybackBridge.busy()))
                SpotifyPlaybackBridge.loadSavedTracks();
            if (ui.button("lyrics-hub:spotify-recent", x + libraryHalf + 6, y, libraryHalf, 23, "Recently Played", !SpotifyPlaybackBridge.busy()))
                SpotifyPlaybackBridge.loadRecentlyPlayed();
            y += 29;
            if (ui.button("lyrics-hub:spotify-playlists-load", x, y, w, 23, "Load Spotify Playlists", !SpotifyPlaybackBridge.busy()))
                SpotifyPlaybackBridge.loadPlaylists();
            y += 28;
            for (int i = 0; i < Math.min(12, SpotifyPlaybackBridge.playlists().size()); i++) {
                SpotifyPlaybackBridge.SpotifyPlaylist playlist = SpotifyPlaybackBridge.playlists().get(i);
                String label = playlist.name() + " · " + playlist.trackCount();
                int playlistNameWidth = Math.max(40, w - 38);
                if (ui.button("lyrics-hub:spotify-playlist:" + i, x, y, playlistNameWidth, 22, ui.fit(label, playlistNameWidth - 8),
                        !SpotifyPlaybackBridge.busy()))
                    SpotifyPlaybackBridge.loadPlaylistTracks(playlist);
                if (ui.button("lyrics-hub:spotify-playlist-play:" + i, x + playlistNameWidth + 4, y, 34, 22, "▶",
                        !SpotifyPlaybackBridge.busy()))
                    SpotifyPlaybackBridge.playPlaylist(playlist);
                y += 25;
            }
            if (!SpotifyPlaybackBridge.selectedPlaylistName().isBlank()) {
                y = ui.paragraph("Playlist: " + SpotifyPlaybackBridge.selectedPlaylistName(),
                        x + 2, y, w - 4, Ui.DIM) + 3;
            }
            if (SpotifyPlaybackBridge.hasCurrentTrack()) {
                ui.card(x, y, w, 48, 8, SpotifyPlaybackBridge.currentPlaying());
                ui.text(ui.fit(SpotifyPlaybackBridge.currentTitle(), w - 18), x + 9, y + 7, Ui.TEXT);
                ui.text(ui.fit(SpotifyPlaybackBridge.currentArtist() + " · "
                        + formatTime(SpotifyPlaybackBridge.currentProgressMs()) + " / "
                        + formatTime(SpotifyPlaybackBridge.currentDurationMs()), w - 18), x + 9, y + 26, Ui.DIM);
                y += 54;
            }
            for (int i = 0; i < Math.min(8, SpotifyPlaybackBridge.devices().size()); i++) {
                SpotifyPlaybackBridge.SpotifyDevice device = SpotifyPlaybackBridge.devices().get(i);
                String label = (device.active() || device.id().equals(SpotifyPlaybackBridge.selectedDeviceId()) ? "● " : "○ ")
                        + (device.name().isBlank() ? device.type() : device.name());
                if (ui.button("lyrics-hub:spotify-device:" + i, x, y, w, 23, ui.fit(label, w - 10),
                        !SpotifyPlaybackBridge.busy())) SpotifyPlaybackBridge.selectDevice(device);
                y += 27;
            }
            int halfControls = (w - 9) / 4;
            String[] actions = {"previous", "resume", "pause", "next"};
            String[] names = {"|◀", "▶", "Ⅱ", "▶|"};
            for (int i = 0; i < actions.length; i++) {
                if (ui.button("lyrics-hub:spotify-control:" + actions[i], x + i * (halfControls + 3), y,
                        halfControls, 24, names[i], !SpotifyPlaybackBridge.busy()))
                    SpotifyPlaybackBridge.controlPlayback(actions[i]);
            }
            y += 31;
        }

        StringBuilder query = ui.textField("lyrics-hub:spotify-search", x, y, w - 78, 27, "Search songs or artists");
        if (ui.button("lyrics-hub:spotify-search-go", x + w - 72, y, 72, 27, "Search",
                SpotifyPlaybackBridge.connected() && !SpotifyPlaybackBridge.busy()))
            SpotifyPlaybackBridge.searchTracks(query.toString());
        y += 34;
        List<SpotifyPlaybackBridge.SpotifyTrack> results = switch (SpotifyPlaybackBridge.collectionMode()) {
            case "playlist" -> SpotifyPlaybackBridge.playlistTracks();
            case "library" -> SpotifyPlaybackBridge.libraryTracks();
            default -> SpotifyPlaybackBridge.searchResults();
        };
        if (results.isEmpty()) {
            String emptyMessage = switch (SpotifyPlaybackBridge.collectionMode()) {
                case "playlist" -> "Playlist ini belum memiliki lagu yang bisa ditampilkan";
                case "library" -> "Belum ada lagu pada koleksi ini";
                case "playlists" -> "Pilih Load Spotify Playlists untuk melihat koleksi";
                default -> "Cari lagu atau artis untuk mulai";
            };
            ui.card(x, y, w, 42, 8, false);
            ui.text(ui.fit(emptyMessage, w - 18), x + 9, y + 15, Ui.DIM);
            y += 47;
        }
        for (int i = 0; i < Math.min(12, results.size()); i++) {
            SpotifyPlaybackBridge.SpotifyTrack item = results.get(i);
            ui.card(x, y, w, 42, 8, false);
            ui.text(ui.fit(item.title(), w - 82), x + 9, y + 7, Ui.TEXT);
            ui.text(ui.fit(item.artist() + " · " + item.durationLabel(), w - 82), x + 9, y + 24, Ui.DIM);
            if (ui.button("lyrics-hub:spotify-play:" + i, x + w - 72, y + 9, 31, 24, "▶",
                    SpotifyPlaybackBridge.connected() && !SpotifyPlaybackBridge.busy()))
                SpotifyPlaybackBridge.playTrack(item);
            if (ui.button("lyrics-hub:spotify-queue:" + i, x + w - 37, y + 9, 28, 24, "+",
                    SpotifyPlaybackBridge.connected() && !SpotifyPlaybackBridge.busy()))
                SpotifyPlaybackBridge.enqueueTrack(item);
            y += 47;
        }
        return y + 5;
    }

    private static int renderYoutube(Ui ui, int x, int y, int w) {
        ui.card(x, y, w, 54, 9, AndroidYoutubePlayer.playing());
        ui.text("YOUTUBE MUSIC", x + 10, y + 8, Ui.DIM);
        ui.text(ui.fit(AndroidYoutubePlayer.title().isBlank() ? "Search and play music directly" : AndroidYoutubePlayer.title(),
                w - 20), x + 10, y + 27, Ui.TEXT);
        y += 62;
        StringBuilder query = ui.textField("lyrics-hub:youtube-search", x, y, w - 78, 27, "Search songs or artists");
        if (ui.button("lyrics-hub:youtube-search-go", x + w - 72, y, 72, 27,
                LyricsMusicHub.searching() ? "Wait…" : "Search", !LyricsMusicHub.searching()))
            LyricsMusicHub.searchYoutube(query.toString());
        y += 34;
        if (!LyricsMusicHub.status().isBlank()) {
            y = ui.paragraph(LyricsMusicHub.status(), x + 2, y, w - 4, Ui.DIM) + 4;
        }
        String playerStatus = AndroidYoutubePlayer.status();
        if (!playerStatus.isBlank()) {
            int queued = AndroidYoutubePlayer.queueSize();
            String queueStatus = playerStatus + "  ·  " + queued + (queued == 1 ? " track queued" : " tracks queued");
            y = ui.paragraph(queueStatus, x + 2, y, w - 4, Ui.DIM) + 4;
        }
        boolean youtubeFailed = !AndroidYoutubePlayer.title().isBlank()
                && !AndroidYoutubePlayer.playing() && !AndroidYoutubePlayer.available()
                && (playerStatus.startsWith("YouTube stream unavailable:")
                || playerStatus.startsWith("YouTube player error:")
                || playerStatus.equals("Android audio error")
                || playerStatus.equals("Android gagal memulai audio"));
        if (youtubeFailed) {
            if (ui.button("lyrics-hub:youtube-retry", x, y, w, 23, "Retry current track", true))
                AndroidYoutubePlayer.retryCurrent();
            y += 28;
        }
        List<String> queuePreview = AndroidYoutubePlayer.queuePreview();
        if (!queuePreview.isEmpty()) {
            if (AndroidYoutubePlayer.shuffleEnabled()) {
                y = ui.paragraph("Shuffle queue · " + queuePreview.size()
                        + (AndroidYoutubePlayer.queueSize() > queuePreview.size() ? "+" : "") + " previewed",
                        x + 2, y, w - 4, Ui.DIM) + 3;
            } else {
                y = ui.paragraph("Up next · " + queuePreview.get(0), x + 2, y, w - 4, Ui.DIM) + 3;
            }
            for (int i = 1; i < queuePreview.size(); i++) {
                y = ui.paragraph("  " + (i + 1) + ". " + queuePreview.get(i),
                        x + 2, y, w - 4, Ui.DIM) + 2;
            }
        }
        ZymuPlaylistStore playlistStore = ZymuPlaylistStore.get();
        int playlistHalf = (w - 6) / 2;
        if (ui.button("lyrics-hub:playlist-new", x, y, playlistHalf, 23, "＋ New playlist", true)) {
            ZymuPlaylistStore.Playlist created = playlistStore.create("Nebula Mix " + (playlistStore.playlistCount()));
            if (created != null) playlistStore.select(created.id);
        }
        if (ui.button("lyrics-hub:playlist-cycle", x + playlistHalf + 6, y, playlistHalf, 23,
                "Switch playlist", playlistStore.playlistCount() > 1)) playlistStore.cycleSelected();
        y += 28;
        ZymuPlaylistStore.Playlist selectedPlaylist = playlistStore.selectedPlaylist();
        String playlistLabel = selectedPlaylist == null ? "Playlist: none" :
                "Playlist: " + selectedPlaylist.name + " · " + selectedPlaylist.tracks.size() + " tracks";
        y = ui.paragraph(playlistLabel, x + 2, y, w - 4, Ui.DIM) + 4;
        String playlistPersistence = playlistStore.persistenceStatus();
        if (playlistPersistence.startsWith("Playlist save failed:")
                || playlistPersistence.startsWith("Playlist load failed:")
                || playlistPersistence.startsWith("Playlist limit reached")
                || playlistPersistence.startsWith("Playlist track limit reached")) {
            y = ui.paragraph(playlistPersistence, x + 2, y, w - 4, Ui.DIM) + 4;
        }
        int viewHalf = (w - 6) / 2;
        if (ui.button("lyrics-hub:youtube-view-catalog", x, y, viewHalf, 23, "Search results", !showPlaylist))
            showPlaylist = false;
        if (ui.button("lyrics-hub:youtube-view-playlist", x + viewHalf + 6, y, viewHalf, 23, "Playlist tracks", showPlaylist))
            showPlaylist = true;
        y += 29;
        if (showPlaylist) {
            if (selectedPlaylist == null || selectedPlaylist.tracks.isEmpty()) {
                ui.card(x, y, w, 48, 8, false);
                ui.text("This playlist is empty", x + 10, y + 16, Ui.DIM);
                y += 55;
            } else {
                int trackIndex = 0;
                for (ZymuPlaylistStore.PlaylistTrack saved : selectedPlaylist.tracks) {
                    final int index = trackIndex++;
                    ui.card(x, y, w, 43, 8, false);
                    ui.text(ui.fit(saved.title, w - 88), x + 9, y + 6, Ui.TEXT);
                    ui.text(ui.fit(saved.artist, w - 88), x + 9, y + 24, Ui.DIM);
                    if (ui.button("lyrics-hub:playlist-play:" + index, x + w - 78, y + 9, 24, 24, "▶", !saved.videoId.isBlank()))
                        AndroidYoutubePlayer.play(toCatalogTrack(saved));
                    if (ui.button("lyrics-hub:playlist-queue:" + index, x + w - 51, y + 9, 22, 24, "+", !saved.videoId.isBlank()))
                        AndroidYoutubePlayer.enqueue(toCatalogTrack(saved));
                    if (ui.button("lyrics-hub:playlist-remove:" + index, x + w - 26, y + 9, 24, 24, "×", true))
                        playlistStore.remove(selectedPlaylist.id, index);
                    y += 48;
                }
                if (ui.button("lyrics-hub:playlist-play-all", x, y, w, 25, "▶ Play playlist", true)) {
                    AndroidYoutubePlayer.clearQueue();
                    for (ZymuPlaylistStore.PlaylistTrack saved : selectedPlaylist.tracks) {
                        LyricsMusicHub.CatalogTrack queued = toCatalogTrack(saved);
                        if (!queued.videoId().isBlank()) AndroidYoutubePlayer.enqueue(queued);
                    }
                    AndroidYoutubePlayer.skipCurrent();
                }
                y += 31;
            }
        }
        if (!showPlaylist) {
        if (!AndroidYoutubePlayer.title().isBlank()) {
            int half = (w - 6) / 2;
            if (ui.button("lyrics-hub:youtube-toggle", x, y, half, 24,
                    AndroidYoutubePlayer.playing() ? "Pause" : "Resume", AndroidYoutubePlayer.available())) {
                if (AndroidYoutubePlayer.playing()) AndroidYoutubePlayer.pause();
                else AndroidYoutubePlayer.resume();
            }
            if (ui.button("lyrics-hub:youtube-stop", x + half + 6, y, half, 24, "Stop", true))
                AndroidYoutubePlayer.stop();
            y += 30;
            if (AndroidYoutubePlayer.durationMs() > 0) {
                int max = (int) Math.min(Integer.MAX_VALUE, AndroidYoutubePlayer.durationMs() / 1000L);
                int current = (int) Math.min(max, AndroidYoutubePlayer.positionMs() / 1000L);
                int selected = ui.slider("lyrics-hub:youtube-seek", x, y, w, current, 0, Math.max(1, max));
                if (selected != current) AndroidYoutubePlayer.seekTo(selected * 1000L);
                y += 20;
            }
        }
        int half = (w - 6) / 2;
        if (ui.button("lyrics-hub:youtube-next", x, y, half, 24, "Next queued", AndroidYoutubePlayer.queueSize() > 0))
            AndroidYoutubePlayer.skipCurrent();
        if (ui.button("lyrics-hub:youtube-clear", x + half + 6, y, half, 24, "Clear queue", AndroidYoutubePlayer.queueSize() > 0))
            AndroidYoutubePlayer.clearQueue();
        y += 29;
        int controlHalf = (w - 6) / 2;
        String shuffleLabel = AndroidYoutubePlayer.shuffleEnabled() ? "Shuffle: ON" : "Shuffle: OFF";
        if (ui.button("lyrics-hub:youtube-shuffle", x, y, controlHalf, 23, shuffleLabel, true))
            AndroidYoutubePlayer.toggleShuffle();
        String repeatLabel = switch (AndroidYoutubePlayer.repeatMode()) {
            case 1 -> "Repeat: ONE";
            case 2 -> "Repeat: ALL";
            default -> "Repeat: OFF";
        };
        if (ui.button("lyrics-hub:youtube-repeat", x + controlHalf + 6, y, controlHalf, 23, repeatLabel, true))
            AndroidYoutubePlayer.cycleRepeatMode();
        y += 30;
        List<LyricsMusicHub.CatalogTrack> results = LyricsMusicHub.youtubeResults();
        for (int i = 0; i < Math.min(10, results.size()); i++) {
            LyricsMusicHub.CatalogTrack item = results.get(i);
            ui.card(x, y, w, 43, 8, false);
            ui.text(ui.fit(item.title(), w - 92), x + 9, y + 6, Ui.TEXT);
            String detail = item.artist().isBlank() ? item.durationLabel() : item.artist() + " · " + item.durationLabel();
            ui.text(ui.fit(detail, w - 92), x + 9, y + 24, Ui.DIM);
            if (ui.button("lyrics-hub:youtube-save:" + i, x + w - 85, y + 9, 24, 24, "♥", true))
                ZymuPlaylistStore.get().addToSelected(item);
            if (ui.button("lyrics-hub:youtube-play:" + i, x + w - 57, y + 9, 25, 24, "▶", true))
                AndroidYoutubePlayer.play(item);
            if (ui.button("lyrics-hub:youtube-queue:" + i, x + w - 29, y + 9, 24, 24, "+", true))
                AndroidYoutubePlayer.enqueue(item);
            y += 48;
        }
        }
        return y + 5;
    }

    private static LyricsMusicHub.CatalogTrack toCatalogTrack(ZymuPlaylistStore.PlaylistTrack saved) {
        String id = saved.videoId == null ? "" : saved.videoId.trim();
        return new LyricsMusicHub.CatalogTrack(id, saved.title, saved.artist, "", 0L,
                id.isBlank() ? "" : "https://i.ytimg.com/vi/" + id + "/mqdefault.jpg",
                id.isBlank() ? "" : "https://music.youtube.com/watch?v=" + id, "YouTube Music");
    }

    private static void control(String source, String action, boolean playing) {
        if (source.contains("spotify")) {
            SpotifyPlaybackBridge.controlPlayback(action);
        } else if (source.contains("youtube")) {
            if ("previous".equals(action)) AndroidYoutubePlayer.seekTo(0L);
            else if ("next".equals(action)) AndroidYoutubePlayer.skipCurrent();
            else if ("pause".equals(action)) AndroidYoutubePlayer.pause();
            else if ("resume".equals(action)) AndroidYoutubePlayer.resume();
        } else if ("previous".equals(action)) {
            NebulaClient.lyricsMobileBridge().previous();
        } else if ("next".equals(action)) {
            NebulaClient.lyricsMobileBridge().next();
        } else {
            NebulaClient.lyricsMobileBridge().playPause();
        }
    }

    private static LyricsTrack currentTrack() {
        if (SpotifyPlaybackBridge.hasCurrentTrack()
                && (SpotifyPlaybackBridge.currentPlaying() || !AndroidYoutubePlayer.playing())) {
            return new LyricsTrack(SpotifyPlaybackBridge.currentTitle(), SpotifyPlaybackBridge.currentArtist(), "",
                    "Spotify", SpotifyPlaybackBridge.currentDurationMs(), SpotifyPlaybackBridge.currentProgressMs(),
                    System.nanoTime(), SpotifyPlaybackBridge.currentPlaying());
        }
        if (!AndroidYoutubePlayer.title().isBlank()) {
            return new LyricsTrack(AndroidYoutubePlayer.title(), AndroidYoutubePlayer.artist(), "",
                    "YouTube Music", AndroidYoutubePlayer.durationMs(), AndroidYoutubePlayer.positionMs(),
                    System.nanoTime(), AndroidYoutubePlayer.playing());
        }
        return NebulaClient.lyricsMobileBridge().latest();
    }

    private static String formatTime(long millis) {
        long seconds = Math.max(0L, millis) / 1000L;
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
    }
}
