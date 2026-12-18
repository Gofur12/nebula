package dev.nebula.client.ui.pages;

import dev.nebula.client.music.LyricsZymuBridge;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Entry page and provider setup for Nebula Client Music Hub. */
public final class MusicHubPage {
    private MusicHubPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:music-hub";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;

        ui.card(px, cy, pw, 58, 10, true);
        ui.text("NEBULA MUSIC HUB", px + 10, cy + 9, Ui.TEXT);
        ui.text("Spotify, YouTube playlists and synchronized lyrics", px + 10, cy + 27, Ui.DIM);
        cy += 68;

        cy = ui.section("Google / YouTube", px, cy, pw);
        ui.card(px, cy, pw, 198, 8, false);
        ui.text("Google OAuth Client ID", px + 10, cy + 9, Ui.TEXT);
        StringBuilder clientId = ui.textField("music:google-client-id", px + 9, cy + 25, pw - 18, 25,
                "Paste Google OAuth Client ID");
        try {
            if (clientId.length() == 0) clientId.append(LyricsZymuBridge.youtubeClientId());
        } catch (RuntimeException ignored) {
        }
        if (ui.button("music:google-save", px + 9, cy + 55, pw - 18, 23, "Save Client ID", false)) {
            try {
                LyricsZymuBridge.configureYouTube(clientId.toString().trim());
            } catch (RuntimeException exception) {
                dev.nebula.client.NebulaClient.LOGGER.warn("Unable to configure YouTube OAuth", exception);
            }
        }
        String status = "disconnected";
        String error = "";
        int playlistCount = 0;
        try {
            status = LyricsZymuBridge.youtubeStatus();
            error = LyricsZymuBridge.youtubeError();
            playlistCount = LyricsZymuBridge.youtubePlaylistCount();
        } catch (RuntimeException exception) {
            error = "Music Hub runtime is not ready.";
        }
        ui.text("Account: " + status + "  •  Playlists: " + playlistCount, px + 10, cy + 86, Ui.DIM);
        int third = (pw - 36) / 3;
        if (ui.button("music:google-login", px + 9, cy + 103, third, 25, "Login", true)) {
            try { LyricsZymuBridge.loginYouTube(); }
            catch (RuntimeException exception) { dev.nebula.client.NebulaClient.LOGGER.warn("Unable to start YouTube login", exception); }
        }
        if (ui.button("music:google-refresh", px + 18 + third, cy + 103, third, 25, "Refresh", false)) {
            try { LyricsZymuBridge.refreshYouTubePlaylists(); }
            catch (RuntimeException exception) { dev.nebula.client.NebulaClient.LOGGER.warn("Unable to refresh YouTube playlists", exception); }
        }
        if (ui.button("music:google-logout", px + 27 + third * 2, cy + 103, third, 25, "Logout", false)) {
            try { LyricsZymuBridge.logoutYouTube(); }
            catch (RuntimeException exception) { dev.nebula.client.NebulaClient.LOGGER.warn("Unable to disconnect YouTube", exception); }
        }
        StringBuilder publicPlaylist = ui.textField("music:youtube-public-playlist", px + 9, cy + 133, pw - 18, 24, "YouTube playlist URL or ID");
        if (ui.button("music:youtube-load-public", px + 9, cy + 162, pw - 18, 24, "Load Public Playlist", false)) {
            try {
                LyricsZymuBridge.loadPublicYouTubePlaylist(publicPlaylist.toString().trim());
            } catch (RuntimeException exception) {
                dev.nebula.client.NebulaClient.LOGGER.warn("Unable to load public YouTube playlist", exception);
            }
        }
        cy += 209;
        try {
            String playlistSummary = LyricsZymuBridge.youtubePlaylistSummary();
            if (!playlistSummary.isBlank()) cy += ui.paragraph("Loaded: " + playlistSummary, px + 4, cy, pw - 8, Ui.DIM) + 6;
        } catch (RuntimeException ignored) {
        }
        if (!error.isBlank()) {
            cy += ui.paragraph(error, px + 4, cy, pw - 8, Ui.DIM) + 6;
        }

        cy = ui.section("Music Hub Player", px, cy, pw);
        ui.card(px, cy, pw, 66, 8, false);
        ui.text("Open the integrated Music Hub", px + 10, cy + 10, Ui.TEXT);
        ui.text("Player, library, themes, lyrics and Android media bridge", px + 10, cy + 29, Ui.DIM);
        if (ui.button("music:open-original", px + 8, cy + 43, pw - 16, 24,
                "Open Music Hub", true)) {
            LyricsZymuBridge.openScreen();
        }
        cy += 76;

        ui.paragraph("Google login opens the official account page in your browser. Nebula only requests YouTube read access; playlist playback remains subject to YouTube's supported playback rules.",
                px + 2, cy, pw - 4, Ui.DIM);
        cy += 58;
        ui.endScroll(id, x, y, w, h, cy);
    }
}
