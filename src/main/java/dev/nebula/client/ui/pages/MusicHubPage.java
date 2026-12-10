package dev.nebula.client.ui.pages;

import dev.nebula.client.music.MusicHubController;
import dev.nebula.client.music.MusicHubController.Snapshot;
import dev.nebula.client.music.lyrics.LyricsStyleSettings;
import dev.nebula.client.music.spotify.SpotifyApiClient;
import dev.nebula.client.music.youtube.YouTubeMusicSearch;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import net.minecraft.client.Minecraft;

/** Native Music Hub page using the existing Nebula UI widgets and shared music controller. */
public final class MusicHubPage {
    private static final String[] TABS = {"Lyrics", "YouTube Music", "Spotify", "Lyrics Style"};
    private MusicHubPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        MusicHubController hub = MusicHubController.get();
        Snapshot s = hub.snapshot();
        int tabW = Math.max(54, (w - 18) / 4), tx = x + 2;
        for (int i = 0; i < TABS.length; i++) {
            if (ui.button("music:tab:" + i, tx, y + 2, tabW - 3, 22, TABS[i], st.musicHubTab == i))
                st.musicHubTab = i;
            tx += tabW;
        }
        int cy = y + 32;
        switch (st.musicHubTab) {
            case 0 -> lyrics(ui, hub, x, cy, w, h - 32);
            case 1 -> youtube(ui, st, hub, s, x, cy, w, h - 32);
            case 2 -> spotify(ui, st, hub, s, x, cy, w, h - 32);
            case 3 -> styles(ui, hub, x, cy, w, h - 32);
            default -> st.musicHubTab = 0;
        }
    }

    private static void lyrics(Ui ui, MusicHubController hub, int x, int y, int w, int h) {
        int cy = ui.beginScroll("scroll:music:lyrics", x, y, w, h);
        var line = hub.lyricsTimeline();
        ui.text("LYRICS", x + 6, cy + 3, Ui.TEXT);
        cy += 22;
        if (!line.hasLyrics()) {
            ui.card(x + 4, cy, w - 12, 48, 8, false);
            ui.text("No lyrics loaded for the current track.", x + 12, cy + 9, Ui.DIM);
            ui.text("Lyrics follow the active provider playback clock.", x + 12, cy + 25, Ui.DIM);
            cy += 56;
        } else {
            if (line.previous() != null) {
                ui.text(ui.fit(line.previous().text(), w - 24), x + 10, cy, Ui.DIM);
                cy += ui.th() + 8;
            }
            ui.card(x + 4, cy, w - 12, 38, 8, true);
            ui.text(ui.fit(line.active() == null ? "Waiting for next lyric…" : line.active().text(),
                    w - 28), x + 12, cy + 12, Ui.TEXT);
            cy += 44;
            if (line.next() != null) {
                ui.text(ui.fit(line.next().text(), w - 24), x + 10, cy, Ui.DIM);
                cy += ui.th() + 8;
            }
        }
        ui.text("Position: " + hub.playbackClock().snapshot().positionMs() + " ms", x + 6, cy + 4, Ui.DIM);
        ui.endScroll("scroll:music:lyrics", x, y, w, h, cy + 24);
    }

    private static void youtube(Ui ui, UiState st, MusicHubController hub, Snapshot s,
                                int x, int y, int w, int h) {
        StringBuilder q = ui.textField("music:youtube:query", x + 4, y, w - 86, 24, "Search title or artist");
        if (ui.button("music:youtube:search", x + w - 76, y, 72, 24, "Search", true) && !q.toString().isBlank())
            hub.searchYouTube(q.toString());
        int listTop = y + 30;
        var audioStatus = hub.youtubeAudioStatus();
        if (audioStatus.state() == dev.nebula.client.music.youtube.YouTubePcmPipeline.State.ERROR) {
            ui.text(ui.fit("Playback error: " + audioStatus.error(), w - 16),
                    x + 7, listTop, 0xFFFF8D9B);
            listTop += 20;
        } else if (audioStatus.state() == dev.nebula.client.music.youtube.YouTubePcmPipeline.State.RESOLVING
                || audioStatus.state() == dev.nebula.client.music.youtube.YouTubePcmPipeline.State.OPENING_STREAM) {
            ui.text("Preparing YouTube audio…", x + 7, listTop, Ui.DIM);
            listTop += 18;
        } else if (audioStatus.state() == dev.nebula.client.music.youtube.YouTubePcmPipeline.State.DECODING) {
            ui.text("YouTube audio: buffering / playing", x + 7, listTop, Ui.DIM);
            listTop += 18;
        }
        var playback = hub.playbackClock().snapshot();
        YouTubeMusicSearch.Track currentTrack = hub.youtubeQueue().current();
        if (currentTrack != null && playback.provider() == dev.nebula.client.music.MusicPlaybackClock.Provider.YOUTUBE_MUSIC) {
            ui.card(x + 3, listTop, w - 10, 46, 7, true);
            ui.musicArtwork(hub.youtubeArtwork(currentTrack), x + 8, listTop + 3, 40);
            ui.text(ui.fit(currentTrack.title(), w - 68), x + 55, listTop + 5, Ui.TEXT);
            ui.text(ui.fit(currentTrack.artist() + " · " + duration(playback.positionMs()) + " / " + duration(currentTrack.durationMs()), w - 68), x + 55, listTop + 22, Ui.DIM);
            listTop += 50;
            int bw = Math.max(38, (w - 30) / 4);
            if (ui.button("music:youtube:previous", x + 4, listTop, bw, 21, "Prev", false)) hub.playPreviousYouTube().exceptionally(f -> null);
            if (ui.button("music:youtube:toggle", x + 8 + bw, listTop, bw, 21, hub.isYouTubePaused() ? "Resume" : "Pause", true)) {
                if (hub.isYouTubePaused()) hub.resumeYouTube(); else hub.pauseYouTube();
            }
            if (ui.button("music:youtube:next", x + 12 + bw * 2, listTop, bw, 21, "Next", false)) hub.playNextYouTube().exceptionally(f -> null);
            if (ui.button("music:youtube:stop", x + 16 + bw * 3, listTop, bw, 21, "Stop", false)) hub.stopYouTube();
            listTop += 25;
            ui.text("YouTube volume: " + hub.youtubeVolumePercent() + "%", x + 7, listTop + 1, Ui.DIM);
            int volume = ui.slider("music:youtube:volume", x + 8, listTop + 17,
                    Math.max(60, w - 24), hub.youtubeVolumePercent(), 0, 100);
            hub.setYouTubeVolumePercent(volume);
            listTop += 38;
        }
        int listHeight = Math.max(24, y + h - listTop);
        int cy = ui.beginScroll("scroll:music:youtube", x, listTop, w, listHeight);
        ui.text("SAVED PLAYLISTS · " + s.playlists().size(), x + 7, cy + 3, Ui.TEXT);
        cy += 20;
        StringBuilder playlistName = ui.textField("music:youtube:playlist-name",
                x + 5, cy, Math.max(70, w - 92), 22, "New playlist name");
        if (ui.button("music:youtube:playlist:create", x + w - 82, cy, 78, 22,
                "Create", true) && !playlistName.toString().isBlank()) {
            hub.createPlaylist(playlistName.toString()).whenComplete((created, failure) ->
                    Minecraft.getInstance().execute(() -> {
                        if (failure != null) st.toast("Playlist creation failed: "
                                + failure.getMessage(), true);
                        else st.toast("Created playlist " + created.name(), false);
                    }));
        }
        cy += 26;
        if (s.playlists().isEmpty()) {
            ui.text("Create a playlist to save your YouTube queue or Spotify tracks.",
                    x + 7, cy + 2, Ui.DIM);
            cy += 20;
        } else {
            for (var playlist : s.playlists()) {
                boolean selected = playlist.id().equals(s.selectedPlaylistId());
                ui.card(x + 3, cy, w - 10, 40, 6, selected);
                ui.text(ui.fit(playlist.name() + " · " + playlist.tracks().size()
                        + " tracks", w - 126), x + 9, cy + 5,
                        selected ? Ui.TEXT : Ui.DIM);
                int actionX = x + w - 116;
                if (ui.button("music:youtube:playlist:select:" + playlist.id(),
                        actionX, cy + 9, 34, 21, "Use", selected)) {
                    hub.selectPlaylist(playlist.id());
                }
                if (ui.button("music:youtube:playlist:load:" + playlist.id(),
                        actionX + 36, cy + 9, 38, 21, "Load", false)) {
                    hub.restoreYouTubeQueue(playlist.id()).whenComplete((count, failure) ->
                            Minecraft.getInstance().execute(() -> st.toast(
                                    failure != null ? "Playlist load failed: " + failure.getMessage()
                                            : "Loaded " + count + " YouTube tracks.", failure != null)));
                }
                if (ui.button("music:youtube:playlist:delete:" + playlist.id(),
                        actionX + 76, cy + 9, 34, 21, "Del", false)) {
                    hub.deletePlaylist(playlist.id()).whenComplete((deleted, failure) ->
                            Minecraft.getInstance().execute(() -> {
                                if (failure != null || !Boolean.TRUE.equals(deleted))
                                    st.toast("Playlist delete failed.", true);
                                else st.toast("Playlist deleted.", false);
                            }));
                    break;
                }
                cy += 44;
            }
        }
        if (!s.selectedPlaylistId().isBlank()) {
            if (ui.button("music:youtube:playlist:save-queue", x + 5, cy + 2,
                    w - 16, 22, "Save current YouTube queue to selected playlist", false)) {
                hub.saveYouTubeQueue(s.selectedPlaylistId()).whenComplete((count, failure) ->
                        Minecraft.getInstance().execute(() -> st.toast(
                                failure != null ? "Could not save queue: " + failure.getMessage()
                                        : "Saved " + count + " new tracks to playlist.", failure != null)));
            }
            cy += 28;
        }
        if (!s.youtubeQueue().isEmpty()) {
            ui.text("QUEUE · " + s.youtubeQueue().size(), x + 7, cy + 3, Ui.TEXT);
            cy += 20;
            for (int i = 0; i < s.youtubeQueue().size(); i++) {
                YouTubeMusicSearch.Track queued = s.youtubeQueue().get(i);
                boolean current = i == s.youtubeQueueIndex();
                ui.card(x + 3, cy, w - 10, 38, 6, current);
                ui.musicArtwork(hub.youtubeArtwork(queued), x + 7, cy + 3, 32);
                ui.text(ui.fit(queued.title(), w - 116), x + 46, cy + 5,
                        current ? Ui.TEXT : Ui.DIM);
                ui.text(ui.fit(queued.artist(), w - 116), x + 46, cy + 20, Ui.DIM);
                if (ui.button("music:youtube:queue:play:" + queued.videoId(),
                        x + w - 105, cy + 8, 44, 21, "Play", current)) {
                    hub.playYouTube(queued).whenComplete((session, failure) ->
                            Minecraft.getInstance().execute(() -> {
                                if (failure != null) st.toast("Queued track failed: "
                                        + failure.getMessage(), true);
                            }));
                }
                if (!current && ui.button("music:youtube:queue:remove:" + queued.videoId(),
                        x + w - 59, cy + 8, 46, 21, "Remove", false)) {
                    hub.removeYouTubeQueueEntry(i);
                    break;
                }
                cy += 42;
            }
        }
        if (s.youtubeLoading()) { ui.text("Searching YouTube Music…", x + 7, cy + 4, Ui.DIM); cy += 20; }
        if (!s.youtubeError().isBlank()) { ui.text(ui.fit(s.youtubeError(), w - 16), x + 7, cy + 3, 0xFFFF8D9B); cy += 22; }
        for (YouTubeMusicSearch.Track t : s.youtubeResults()) {
            ui.card(x + 3, cy, w - 10, 48, 7, false);
            ui.musicArtwork(hub.youtubeArtwork(t), x + 8, cy + 4, 40);
            ui.text(ui.fit(t.title(), w - 158), x + 55, cy + 7, Ui.TEXT);
            ui.text(ui.fit(t.artist() + " · " + duration(t.durationMs()), w - 158),
                    x + 55, cy + 25, Ui.DIM);
            if (ui.button("music:youtube:play:" + t.videoId(), x + w - 108, cy + 13, 44, 22, "Play", true)) {
                hub.playYouTube(t).whenComplete((session, failure) ->
                        Minecraft.getInstance().execute(() -> {
                            if (failure != null) st.toast("YouTube playback failed: "
                                    + failure.getMessage(), true);
                            else st.toast("Loading " + t.title(), false);
                        }));
            }
            if (ui.button("music:youtube:add:" + t.videoId(), x + w - 58, cy + 13, 44, 22, "+Q", true))
                hub.enqueueYouTube(t);
            cy += 52;
        }
        if (!s.youtubeContinuation().isBlank() && ui.button("music:youtube:more", x + 5, cy + 3, w - 16, 22, "Load more", false))
            hub.loadMoreYouTube();
        ui.endScroll("scroll:music:youtube", x, listTop, w, listHeight, cy + 28);
    }

    private static void spotify(Ui ui, UiState st, MusicHubController hub, Snapshot s,
                                int x, int y, int w, int h) {
        StringBuilder id = ui.textField("music:spotify:client-id", x + 4, y, w - 90, 22, "Spotify Developer Client ID");
        if (ui.button("music:spotify:login", x + w - 82, y, 78, 22, s.spotifyConnected() ? "Connected" : "Login", true)
                && !s.spotifyConnected() && !id.toString().isBlank()) {
            hub.setSpotifyClientId(id.toString().trim());
            hub.loginSpotify().whenComplete((result, error) -> Minecraft.getInstance().execute(() -> {
                if (error != null) st.toast("Spotify login failed.", true);
                else if (hub.snapshot().spotifyConnected()) st.toast("Spotify connected.", false);
                else st.toast("Spotify login did not complete.", true);
            }));
        }
        int cy = y + 27;
        ui.text("Status: " + s.spotifyStatus(), x + 7, cy, Ui.DIM);
        cy += 18;
        if (s.spotifyConnected()) {
            if (ui.button("music:spotify:refresh-devices", x + 5, cy, w - 16, 20,
                    st.spotifyDevicesLoading ? "Loading devices…" : "Refresh Connect devices", false)
                    && !st.spotifyDevicesLoading) {
                st.spotifyDevicesLoading = true;
                hub.spotifyDevices().whenComplete((result, failure) -> Minecraft.getInstance().execute(() -> {
                    st.spotifyDevicesLoading = false;
                    if (failure != null || result == null || !result.success()) {
                        st.toast("Could not load Spotify devices: "
                                + (failure != null ? failure.getMessage()
                                : result == null ? "No response." : result.error()), true);
                    } else {
                        st.spotifyDevices = result.value() == null ? java.util.List.of() : result.value();
                        st.toast("Spotify devices refreshed.", false);
                    }
                }));
            }
            cy += 23;
            if (st.spotifyDevices.isEmpty()) {
                ui.text("No Connect devices loaded. Refresh to find devices.", x + 7, cy, Ui.DIM);
                cy += 17;
            } else {
                for (SpotifyApiClient.Device device : st.spotifyDevices) {
                    String deviceId = device.id();
                    boolean active = device.active() || deviceId.equals(st.spotifySelectedDeviceId);
                    String label = device.name() + " · " + device.type()
                            + (device.restricted() ? " · Restricted" : "") + (active ? "  ✓" : "");
                    if (ui.button("music:spotify:device:" + deviceId, x + 5, cy, w - 16, 20,
                            ui.fit(label, w - 28), active)) {
                        st.spotifySelectedDeviceId = deviceId;
                        spotifyAction(hub.spotifyTransferPlayback(deviceId), st, "Device switch");
                    }
                    cy += 23;
                    if (cy > y + 88) break;
                }
            }
        }
        SpotifyApiClient.Playback playback = s.spotifyPlayback();
        if (playback != null && playback.track() != null) {
            SpotifyApiClient.Track now = playback.track();
            ui.card(x + 3, cy, w - 10, 48, 7, true);
            ui.musicArtwork(hub.spotifyArtwork(now), x + 8, cy + 4, 40);
            ui.text(ui.fit(now.title(), w - 68), x + 55, cy + 5, Ui.TEXT);
            ui.text(ui.fit(now.artist(), w - 68), x + 55, cy + 21, Ui.DIM);
            long durationMs = Math.max(1L, now.durationMs());
            int percent = (int) Math.max(0L, Math.min(100L,
                    playback.progressMs() * 100L / durationMs));
            ui.text(percent + "% · " + duration(playback.progressMs()) + " / "
                    + duration(now.durationMs()), x + 55, cy + 34, Ui.DIM);
            cy += 52;
            int bw = Math.max(48, (w - 24) / 3);
            if (ui.button("music:spotify:previous", x + 4, cy, bw, 21, "Previous", false))
                spotifyAction(hub.spotifyPrevious(playback.deviceId()), st, "Previous track");
            if (ui.button("music:spotify:toggle", x + 8 + bw, cy, bw, 21,
                    playback.playing() ? "Pause" : "Resume", true)) {
                var action = playback.playing() ? hub.spotifyPause(playback.deviceId())
                        : hub.spotifyResume(playback.deviceId());
                spotifyAction(action, st, playback.playing() ? "Paused" : "Resumed");
            }
            if (ui.button("music:spotify:next", x + 12 + bw * 2, cy, bw, 21, "Next", false))
                spotifyAction(hub.spotifyNext(playback.deviceId()), st, "Next track");
            cy += 24;
            int seekW = Math.max(42, (w - 26) / 2);
            if (ui.button("music:spotify:seek-back", x + 4, cy, seekW, 20, "−10 sec", false))
                spotifyAction(hub.spotifySeek(playback.deviceId(), Math.max(0L, playback.progressMs() - 10_000L)),
                        st, "Seek backward");
            if (ui.button("music:spotify:seek-forward", x + 10 + seekW, cy, seekW, 20, "+10 sec", false))
                spotifyAction(hub.spotifySeek(playback.deviceId(),
                        Math.min(now.durationMs(), playback.progressMs() + 10_000L)), st, "Seek forward");
            cy += 23;
            ui.text("Volume: " + playback.volumePercent() + "%", x + 7, cy + 1, Ui.DIM);
            cy += 17;
            if (ui.button("music:spotify:volume-down", x + 4, cy, seekW, 20, "−5%", false))
                spotifyAction(hub.spotifySetVolume(playback.deviceId(), Math.max(0, playback.volumePercent() - 5)),
                        st, "Volume change");
            if (ui.button("music:spotify:volume-up", x + 10 + seekW, cy, seekW, 20, "+5%", false))
                spotifyAction(hub.spotifySetVolume(playback.deviceId(), Math.min(100, playback.volumePercent() + 5)),
                        st, "Volume change");
            cy += 25;
        } else {
            ui.text("No active Spotify playback device.", x + 7, cy, Ui.DIM);
            cy += 19;
        }
        if (!s.spotifyPlaybackError().isBlank()) {
            ui.text(ui.fit(s.spotifyPlaybackError(), w - 16), x + 7, cy, 0xFFFF8D9B);
            cy += 19;
        }
        int toggleW = Math.max(48, (w - 24) / 2);
        if (ui.button("music:spotify:view:tracks", x + 4, cy, toggleW, 21, "Tracks", !st.spotifyShowPlaylists))
            st.spotifyShowPlaylists = false;
        if (ui.button("music:spotify:view:playlists", x + 10 + toggleW, cy, toggleW, 21, "Playlists", st.spotifyShowPlaylists)) {
            st.spotifyShowPlaylists = true;
            if (st.spotifyPlaylists.isEmpty() && !st.spotifyPlaylistsLoading) loadSpotifyPlaylists(hub, st);
        }
        cy += 25;
        if (!st.spotifyShowPlaylists) {
            StringBuilder q = ui.textField("music:spotify:query", x + 4, cy, w - 86, 22, "Search Spotify tracks");
            if (ui.button("music:spotify:search", x + w - 82, cy, 78, 22, "Search", false) && !q.toString().isBlank())
                hub.searchSpotify(q.toString());
            cy += 28;
        } else {
            if (ui.button("music:spotify:refresh-playlists", x + 4, cy, w - 12, 21,
                    st.spotifyPlaylistsLoading ? "Loading playlists…" : "Refresh playlists", false)
                    && !st.spotifyPlaylistsLoading) loadSpotifyPlaylists(hub, st);
            cy += 25;
        }
        int sy = cy, sh = Math.max(24, h - (cy - y));
        cy = ui.beginScroll("scroll:music:spotify", x, sy, w, sh);
        if (!st.spotifyShowPlaylists) {
            if (s.spotifyLoading()) { ui.text("Searching Spotify…", x + 7, cy + 3, Ui.DIM); cy += 20; }
            if (!s.spotifyError().isBlank()) { ui.text(ui.fit(s.spotifyError(), w - 16), x + 7, cy + 3, 0xFFFF8D9B); cy += 22; }
            for (SpotifyApiClient.Track t : s.spotifyResults()) {
                ui.card(x + 3, cy, w - 10, 48, 7, false);
                ui.musicArtwork(hub.spotifyArtwork(t), x + 8, cy + 4, 40);
                ui.text(ui.fit(t.title(), w - 158), x + 55, cy + 5, Ui.TEXT);
                ui.text(ui.fit(t.artist() + " · " + t.album(), w - 158), x + 55, cy + 19, Ui.DIM);
                ui.text(duration(t.durationMs()), x + 55, cy + 33, Ui.DIM);
                if (!s.selectedPlaylistId().isBlank()
                        && ui.button("music:spotify:save:" + t.id(), x + w - 112, cy + 13,
                        42, 22, "Save", false)) {
                    String targetPlaylist = s.selectedPlaylistId();
                    hub.importSpotifyTracks(targetPlaylist, java.util.List.of(t))
                            .whenComplete((count, failure) -> Minecraft.getInstance().execute(() ->
                                    st.toast(failure != null ? "Could not save Spotify track: "
                                            + failure.getMessage()
                                            : count > 0 ? "Saved track to Nebula playlist."
                                            : "Track already exists in that playlist.", failure != null)));
                }
                if (ui.button("music:spotify:play:" + t.id(), x + w - 66, cy + 13, 52, 22, "Play", true)) {
                    String deviceId = playback == null ? null : playback.deviceId();
                    spotifyAction(hub.spotifyPlay(deviceId, t), st, "Spotify playback");
                }
                cy += 52;
            }
            if (s.selectedPlaylistId().isBlank()) {
                ui.text("Select a Nebula playlist in the YouTube Music tab to save Spotify tracks.",
                        x + 7, cy + 2, Ui.DIM);
                cy += 20;
            }
        } else if (!st.spotifySelectedPlaylistId.isBlank()) {
            if (!s.selectedPlaylistId().isBlank()
                    && ui.button("music:spotify:playlist:import-loaded", x + 4, cy,
                    w - 16, 21, "Save loaded tracks to Nebula playlist", false)) {
                String targetPlaylist = s.selectedPlaylistId();
                java.util.List<SpotifyApiClient.Track> loadedTracks =
                        java.util.List.copyOf(st.spotifyPlaylistTracks);
                hub.importSpotifyTracks(targetPlaylist, loadedTracks)
                        .whenComplete((count, failure) -> Minecraft.getInstance().execute(() ->
                                st.toast(failure != null ? "Playlist import failed: " + failure.getMessage()
                                        : "Imported " + count + " new Spotify tracks.", failure != null)));
            }
            if (!s.selectedPlaylistId().isBlank()) cy += 25;
            if (ui.button("music:spotify:playlist:back", x + 4, cy, 64, 20, "← Back", false)) {
                st.spotifySelectedPlaylistId = "";
                st.spotifyPlaylistTracks = java.util.List.of();
                st.spotifyPlaylistNext = "";
            }
            cy += 23;
            if (!st.spotifyPlaylistTracksError.isBlank()) {
                ui.text(ui.fit(st.spotifyPlaylistTracksError, w - 16), x + 7, cy + 3, 0xFFFF8D9B);
                cy += 22;
            }
            if (st.spotifyPlaylistTracksLoading) { ui.text("Loading playlist tracks…", x + 7, cy + 3, Ui.DIM); cy += 20; }
            for (SpotifyApiClient.Track t : st.spotifyPlaylistTracks) {
                ui.card(x + 3, cy, w - 10, 48, 7, false);
                ui.musicArtwork(hub.spotifyArtwork(t), x + 8, cy + 4, 40);
                ui.text(ui.fit(t.title(), w - 68), x + 55, cy + 5, Ui.TEXT);
                ui.text(ui.fit(t.artist() + " · " + t.album(), w - 68), x + 55, cy + 19, Ui.DIM);
                ui.text(duration(t.durationMs()), x + 55, cy + 33, Ui.DIM);
                if (ui.button("music:spotify:playlist:play:" + t.id(), x + w - 66, cy + 13, 52, 22, "Play", true)) {
                    spotifyAction(hub.spotifyPlay(playback == null ? null : playback.deviceId(), t), st, "Spotify playback");
                }
                cy += 52;
            }
            if (!st.spotifyPlaylistNext.isBlank() && ui.button("music:spotify:playlist:more", x + 5, cy + 3, w - 16, 22, "Load more tracks", false))
                loadSpotifyPlaylistTracks(hub, st, st.spotifySelectedPlaylistId, st.spotifyPlaylistNext, true);
            if (!st.spotifyPlaylistNext.isBlank()) cy += 28;
        } else {
            if (!st.spotifyPlaylistsError.isBlank()) {
                ui.text(ui.fit(st.spotifyPlaylistsError, w - 16), x + 7, cy + 3, 0xFFFF8D9B);
                cy += 22;
            }
            if (st.spotifyPlaylistsLoading) { ui.text("Loading playlists…", x + 7, cy + 3, Ui.DIM); cy += 20; }
            for (SpotifyApiClient.Playlist playlist : st.spotifyPlaylists) {
                ui.card(x + 3, cy, w - 10, 48, 7, false);
                ui.musicArtwork(hub.spotifyPlaylistArtwork(playlist), x + 8, cy + 4, 40);
                ui.text(ui.fit(playlist.name(), w - 108), x + 55, cy + 7, Ui.TEXT);
                ui.text(ui.fit(playlist.owner() + " · " + playlist.trackCount() + " tracks", w - 108), x + 55, cy + 25, Ui.DIM);
                if (ui.button("music:spotify:playlist:open:" + playlist.id(), x + w - 54, cy + 13, 40, 22, "Open", true)) {
                    st.spotifySelectedPlaylistId = playlist.id();
                    st.spotifyPlaylistTracks = java.util.List.of();
                    st.spotifyPlaylistNext = "";
                    st.spotifyPlaylistTracksError = "";
                    loadSpotifyPlaylistTracks(hub, st, playlist.id(), null, false);
                }
                cy += 52;
            }
        }
        ui.endScroll("scroll:music:spotify", x, sy, w, sh, cy + 4);
    }

    private static void loadSpotifyPlaylists(MusicHubController hub, UiState state) {
        state.spotifyPlaylistsLoading = true;
        state.spotifyPlaylistsError = "";
        hub.loadSpotifyPlaylists(50, null).whenComplete((result, failure) ->
                Minecraft.getInstance().execute(() -> {
                    state.spotifyPlaylistsLoading = false;
                    if (failure != null || result == null || !result.success()) {
                        state.spotifyPlaylistsError = failure != null ? failure.getMessage()
                                : result == null ? "No response from Spotify." : result.error();
                    } else {
                        state.spotifyPlaylists = result.value() == null ? java.util.List.of() : result.value();
                        state.spotifyPlaylistsError = state.spotifyPlaylists.isEmpty()
                                ? "No playlists found for this Spotify account." : "";
                    }
                }));
    }

    private static void loadSpotifyPlaylistTracks(MusicHubController hub, UiState state,
            String playlistId, String nextUrl, boolean append) {
        if (state.spotifyPlaylistTracksLoading) return;
        state.spotifyPlaylistTracksLoading = true;
        state.spotifyPlaylistTracksError = "";
        hub.loadSpotifyPlaylistItems(playlistId, 50, nextUrl).whenComplete((result, failure) ->
                Minecraft.getInstance().execute(() -> {
                    state.spotifyPlaylistTracksLoading = false;
                    if (failure != null || result == null || !result.success() || result.value() == null) {
                        state.spotifyPlaylistTracksError = failure != null ? failure.getMessage()
                                : result == null ? "No response from Spotify."
                                : result.error().isBlank() ? "Could not load playlist tracks." : result.error();
                    } else {
                        java.util.ArrayList<SpotifyApiClient.Track> tracks = new java.util.ArrayList<>();
                        if (append) tracks.addAll(state.spotifyPlaylistTracks);
                        tracks.addAll(result.value().tracks());
                        state.spotifyPlaylistTracks = java.util.List.copyOf(tracks);
                        state.spotifyPlaylistNext = result.value().nextUrl();
                    }
                }));
    }

    private static void spotifyAction(
            java.util.concurrent.CompletableFuture<SpotifyApiClient.ApiResult<Boolean>> action,
            UiState state, String successMessage) {
        action.whenComplete((result, failure) -> Minecraft.getInstance().execute(() -> {
            if (failure != null) {
                state.toast(successMessage + " failed: " + failure.getMessage(), true);
            } else if (result == null || !result.success()) {
                state.toast(successMessage + " failed: "
                        + (result == null ? "No response from Spotify." : result.error()), true);
            } else {
                state.toast(successMessage + " requested.", false);
            }
        }));
    }

    private static String duration(long millis) {
        long seconds = Math.max(0, millis / 1000);
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    private static void styles(Ui ui, MusicHubController hub, int x, int y, int w, int h) {
        LyricsStyleSettings current = hub.lyricsStyle();
        ui.text("Lyrics visual style", x + 6, y + 3, Ui.TEXT);
        int scrollTop = y + 20;
        int scrollHeight = Math.max(1, h - 20);
        int cy = ui.beginScroll("scroll:music:styles", x, scrollTop, w, scrollHeight);
        int gap = 4;
        int colW = Math.max(40, (w - 18) / 2);
        LyricsStyleSettings.Style[] styles = LyricsStyleSettings.Style.values();
        for (int i = 0; i < styles.length; i++) {
            LyricsStyleSettings.Style style = styles[i];
            int col = i % 2;
            int row = i / 2;
            if (ui.button("music:style:" + style.name(), x + 4 + col * (colW + gap),
                    cy + row * 24, colW, 21, style.sourceName(), current.style() == style)) {
                current = new LyricsStyleSettings(style, current.font(), current.textSize(),
                        current.activeColor(), current.inactiveColor(), current.accentColor(),
                        current.opacity(), current.glow(), current.animated(), current.transitionSpeed(),
                        current.position(), current.scale(), current.extraEffects());
                hub.setLyricsStyle(current);
            }
        }
        cy += 4 * 24 + 3;
        ui.text("Text size: " + Math.round(current.textSize()), x + 6, cy, Ui.DIM);
        cy += 13;
        float size = ui.slider("music:style:size", x + 7, cy, w - 24,
                Math.round(current.textSize()), 8, 48);
        cy += 18;
        ui.text("Opacity: " + Math.round(current.opacity() * 100) + "%", x + 6, cy, Ui.DIM);
        cy += 13;
        int opacity = ui.slider("music:style:opacity", x + 7, cy, w - 24,
                Math.round(current.opacity() * 100), 10, 100);
        cy += 18;
        ui.text("Glow: " + Math.round(current.glow() * 100) + "%", x + 6, cy, Ui.DIM);
        cy += 13;
        int glow = ui.slider("music:style:glow", x + 7, cy, w - 24,
                Math.round(current.glow() * 100), 0, 200);
        cy += 18;
        ui.text("Transition: " + String.format(java.util.Locale.ROOT, "%.1fx", current.transitionSpeed()),
                x + 6, cy, Ui.DIM);
        cy += 13;
        int speed = ui.slider("music:style:speed", x + 7, cy, w - 24,
                Math.round(current.transitionSpeed() * 10), 1, 40);
        cy += 18;
        ui.text("Scale: " + Math.round(current.scale() * 100) + "%", x + 6, cy, Ui.DIM);
        cy += 13;
        int scale = ui.slider("music:style:scale", x + 7, cy, w - 24,
                Math.round(current.scale() * 100), 50, 200);
        cy += 19;
        int half = Math.max(42, (w - 22) / 2);
        if (ui.button("music:style:position", x + 4, cy, half, 21,
                "Position: " + current.position().name().replace('_', ' '), false)) {
            LyricsStyleSettings.Position[] values = LyricsStyleSettings.Position.values();
            current = copyStyle(current, current.style(), current.textSize(), current.opacity(),
                    current.glow(), current.transitionSpeed(), current.scale(),
                    values[(current.position().ordinal() + 1) % values.length],
                    current.animated(), current.extraEffects(), current.activeColor(),
                    current.inactiveColor(), current.accentColor());
        }
        if (ui.button("music:style:palette", x + 10 + half, cy, half, 21, "Color palette", false)) {
            int[][] palettes = {
                    {0xFFFFFFFF, 0xFFB8B8C8, 0xFFB56CFF},
                    {0xFFFFE8A3, 0xFFB9A9D8, 0xFFFF77C8},
                    {0xFFB8F7FF, 0xFF8499B8, 0xFF62D9FF},
                    {0xFFFFB8B8, 0xFFC2A6B8, 0xFFFF6B86}
            };
            int currentPalette = 0;
            for (int i = 0; i < palettes.length; i++)
                if (current.activeColor() == palettes[i][0]) currentPalette = i;
            int[] next = palettes[(currentPalette + 1) % palettes.length];
            current = copyStyle(current, current.style(), current.textSize(), current.opacity(),
                    current.glow(), current.transitionSpeed(), current.scale(), current.position(),
                    current.animated(), current.extraEffects(), next[0], next[1], next[2]);
        }
        cy += 24;
        if (ui.button("music:style:animated", x + 4, cy, half, 21,
                "Animation: " + (current.animated() ? "ON" : "OFF"), current.animated()))
            current = copyStyle(current, current.style(), current.textSize(), current.opacity(),
                    current.glow(), current.transitionSpeed(), current.scale(), current.position(),
                    !current.animated(), current.extraEffects(), current.activeColor(),
                    current.inactiveColor(), current.accentColor());
        if (ui.button("music:style:effects", x + 10 + half, cy, half, 21,
                "Extra FX: " + (current.extraEffects() ? "ON" : "OFF"), current.extraEffects()))
            current = copyStyle(current, current.style(), current.textSize(), current.opacity(),
                    current.glow(), current.transitionSpeed(), current.scale(), current.position(),
                    current.animated(), !current.extraEffects(), current.activeColor(),
                    current.inactiveColor(), current.accentColor());
        current = copyStyle(current, current.style(), size, opacity / 100f, glow / 100f,
                speed / 10f, scale / 100f, current.position(), current.animated(),
                current.extraEffects(), current.activeColor(), current.inactiveColor(), current.accentColor());
        hub.setLyricsStyle(current);
        cy += 24;
        ui.text("Active: " + current.style().sourceName(), x + 6, cy, Ui.DIM);
        ui.endScroll("scroll:music:styles", x, scrollTop, w, scrollHeight, cy + 20);
    }

    private static LyricsStyleSettings copyStyle(LyricsStyleSettings base,
            LyricsStyleSettings.Style style, float size, float opacity, float glow,
            float speed, float scale, LyricsStyleSettings.Position position,
            boolean animated, boolean extraEffects, int active, int inactive, int accent) {
        return new LyricsStyleSettings(style, base.font(), size, active, inactive, accent,
                opacity, glow, animated, speed, position, scale, extraEffects);
    }
}