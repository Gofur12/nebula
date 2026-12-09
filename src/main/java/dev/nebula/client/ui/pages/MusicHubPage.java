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
            case 1 -> youtube(ui, hub, s, x, cy, w, h - 32);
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

    private static void youtube(Ui ui, MusicHubController hub, Snapshot s,
                                int x, int y, int w, int h) {
        StringBuilder q = ui.textField("music:youtube:query", x + 4, y, w - 86, 24, "Search title or artist");
        if (ui.button("music:youtube:search", x + w - 76, y, 72, 24, "Search", true) && !q.toString().isBlank())
            hub.searchYouTube(q.toString());
        int cy = ui.beginScroll("scroll:music:youtube", x, y + 30, w, h - 30);
        if (s.youtubeLoading()) { ui.text("Searching YouTube Music…", x + 7, cy + 4, Ui.DIM); cy += 20; }
        if (!s.youtubeError().isBlank()) { ui.text(ui.fit(s.youtubeError(), w - 16), x + 7, cy + 3, 0xFFFF8D9B); cy += 22; }
        for (YouTubeMusicSearch.Track t : s.youtubeResults()) {
            ui.card(x + 3, cy, w - 10, 48, 7, false);
            ui.musicArtwork(hub.youtubeArtwork(t), x + 8, cy + 4, 40);
            ui.text(ui.fit(t.title(), w - 158), x + 55, cy + 7, Ui.TEXT);
            ui.text(ui.fit(t.artist() + " · " + duration(t.durationMs()), w - 158),
                    x + 55, cy + 25, Ui.DIM);
            if (ui.button("music:youtube:add:" + t.videoId(), x + w - 78, cy + 13, 64, 22, "Queue", true))
                hub.enqueueYouTube(t);
            cy += 52;
        }
        if (!s.youtubeContinuation().isBlank() && ui.button("music:youtube:more", x + 5, cy + 3, w - 16, 22, "Load more", false))
            hub.loadMoreYouTube();
        ui.endScroll("scroll:music:youtube", x, y + 30, w, h - 30, cy + 28);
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
        StringBuilder q = ui.textField("music:spotify:query", x + 4, cy, w - 86, 22, "Search Spotify tracks");
        if (ui.button("music:spotify:search", x + w - 82, cy, 78, 22, "Search", false) && !q.toString().isBlank())
            hub.searchSpotify(q.toString());
        cy += 28;
        int sy = cy, sh = Math.max(24, h - (cy - y));
        cy = ui.beginScroll("scroll:music:spotify", x, sy, w, sh);
        if (s.spotifyLoading()) { ui.text("Searching Spotify…", x + 7, cy + 3, Ui.DIM); cy += 20; }
        if (!s.spotifyError().isBlank()) { ui.text(ui.fit(s.spotifyError(), w - 16), x + 7, cy + 3, 0xFFFF8D9B); cy += 22; }
        for (SpotifyApiClient.Track t : s.spotifyResults()) {
            ui.card(x + 3, cy, w - 10, 48, 7, false);
            ui.musicArtwork(hub.spotifyArtwork(t), x + 8, cy + 4, 40);
            ui.text(ui.fit(t.title(), w - 68), x + 55, cy + 5, Ui.TEXT);
            ui.text(ui.fit(t.artist() + " · " + t.album(), w - 68), x + 55, cy + 19, Ui.DIM);
            ui.text(duration(t.durationMs()), x + 55, cy + 33, Ui.DIM);
            if (ui.button("music:spotify:play:" + t.id(), x + w - 66, cy + 13, 52, 22, "Play", true)) {
                String deviceId = playback == null ? null : playback.deviceId();
                spotifyAction(hub.spotifyPlay(deviceId, t), st, "Spotify playback");
            }
            cy += 52;
        }
        ui.endScroll("scroll:music:spotify", x, sy, w, sh, cy + 4);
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
        ui.text("Lyrics visual style", x + 6, y + 4, Ui.TEXT);
        int cy = y + 25;
        for (LyricsStyleSettings.Style style : LyricsStyleSettings.Style.values()) {
            boolean selected = current.style() == style;
            if (ui.button("music:style:" + style.name(), x + 4, cy, w - 12, 22,
                    style.sourceName() + (selected ? "  ✓" : ""), selected)) {
                hub.setLyricsStyle(new LyricsStyleSettings(style, current.font(), current.textSize(),
                        current.activeColor(), current.inactiveColor(), current.accentColor(),
                        current.opacity(), current.glow(), current.animated(), current.transitionSpeed(),
                        current.position(), current.scale(), current.extraEffects()));
                current = hub.lyricsStyle();
            }
            cy += 26;
            if (cy > y + h - 20) break;
        }
        ui.text("Selected: " + current.style().sourceName(), x + 6, y + h - 16, Ui.DIM);
    }
}