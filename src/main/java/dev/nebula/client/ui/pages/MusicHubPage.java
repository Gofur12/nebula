package dev.nebula.client.ui.pages;

import dev.nebula.client.music.MusicHubRuntime;
import dev.nebula.client.music.MusicLyrics;
import dev.nebula.client.music.MusicPlaybackState;
import dev.nebula.client.music.MusicTrack;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import net.minecraft.client.Minecraft;

/** Dedicated Music Hub page connected to Nebula's provider runtime. */
public final class MusicHubPage {
    private MusicHubPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:music-hub";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;

        ui.card(px, cy, pw, 54, 10, true);
        ui.text("NEBULA MUSIC HUB", px + 10, cy + 9, Ui.TEXT);
        ui.text("One music space inside Nebula Client", px + 10, cy + 26, Ui.DIM);
        ui.chip("ANDROID BRIDGE", px + pw - 104, cy + 9, true);
        cy += 62;

        MusicPlaybackState state = MusicHubRuntime.state();
        MusicTrack track = state.current();
        cy = ui.section("Now playing", px, cy, pw);
        ui.card(px, cy, pw, 72, 8, false);
        ui.text(track.isEmpty() ? "No track detected" : track.title, px + 9, cy + 8, Ui.TEXT);
        ui.text(track.artist.isEmpty() ? "Waiting for media metadata" : track.artist, px + 9, cy + 24, Ui.DIM);
        String timing = track.durationMs > 0 ? format(track.positionNow()) + " / " + format(track.durationMs)
                : (track.playing ? "Playing" : "Paused / idle");
        ui.text(timing, px + 9, cy + 40, Ui.DIM);
        ui.text(MusicHubRuntime.providerStatus(), px + 9, cy + 55, Ui.DIM);
        cy += 80;

        cy = ui.section("Playback controls", px, cy, pw);
        if (ui.button("music:playpause", px, cy, pw, 24, track.playing ? "Pause" : "Play / Resume", true))
            MusicHubRuntime.playPause();
        cy += 28;
        if (ui.button("music:previous", px, cy, pw, 24, "Previous track", false))
            MusicHubRuntime.previous();
        cy += 28;
        if (ui.button("music:next", px, cy, pw, 24, "Next track", false))
            MusicHubRuntime.next();
        cy += 32;

        cy = ui.section("Synchronized lyrics", px, cy, pw);
        MusicLyrics lyrics = MusicHubRuntime.lyrics();
        int active = lyrics.activeLine(track.positionNow());
        if (active >= 0 && active < lyrics.lines.size()) {
            ui.card(px, cy, pw, 48, 8, false);
            ui.text(lyrics.lines.get(active).text, px + 9, cy + 8, Ui.TEXT);
            if (active + 1 < lyrics.lines.size())
                ui.text(lyrics.lines.get(active + 1).text, px + 9, cy + 27, Ui.DIM);
            cy += 56;
        } else {
            ui.card(px, cy, pw, 38, 8, false);
            String message = lyrics.status == MusicLyrics.Status.NOT_FOUND
                    ? "No LRC file found — add one in config/nebula/lyrics/"
                    : "Lyrics will sync when a matching LRC file is available";
            ui.text(message, px + 9, cy + 12, Ui.DIM);
            cy += 46;
        }

        cy = ui.section("Streaming platforms", px, cy, pw);
        if (ui.button("music:spotify", px, cy, pw, 25, "Copy Spotify URL", true))
            copy("https://open.spotify.com/");
        cy += 30;
        if (ui.button("music:youtube", px, cy, pw, 25, "Copy YouTube Music URL", false))
            copy("https://music.youtube.com/");
        cy += 34;

        cy = ui.section("Library and appearance", px, cy, pw);
        ui.card(px, cy, pw, 54, 8, false);
        ui.text("Local playlists and saved tracks", px + 9, cy + 8, Ui.TEXT);
        ui.text("Cover art, HUD, themes and custom fonts", px + 9, cy + 25, Ui.DIM);
        ui.text("LRC sidecars: Artist - Title.lrc or Title.lrc", px + 9, cy + 40, Ui.DIM);
        cy += 62;

        ui.card(px, cy, pw, 44, 8, false);
        ui.text("Bridge receiver: " + MusicHubRuntime.receiverAddress(), px + 9, cy + 7, Ui.TEXT);
        ui.paragraph("Companion app can POST track state and poll /command for playback requests.", px + 9, cy + 21, pw - 18, Ui.DIM);
        cy += 52;
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static String format(long ms) {
        long seconds = Math.max(0L, ms) / 1000L;
        return (seconds / 60L) + ":" + String.format(java.util.Locale.ROOT, "%02d", seconds % 60L);
    }
    private static void copy(String value) {
        try { Minecraft.getInstance().keyboardHandler.setClipboard(value); }
        catch (RuntimeException ignored) {}
    }
}
