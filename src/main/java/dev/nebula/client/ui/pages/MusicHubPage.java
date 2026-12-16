package dev.nebula.client.ui.pages;

import dev.nebula.client.music.MusicHubRuntime;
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
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;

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
        String timing = track.durationMs > 0
                ? format(track.positionNow()) + " / " + format(track.durationMs)
                : (track.playing ? "Playing" : "Paused / idle");
        ui.text(timing, px + 9, cy + 40, Ui.DIM);
        ui.text(MusicHubRuntime.providerStatus(), px + 9, cy + 55, Ui.DIM);
        cy += 80;

        cy = ui.section("Streaming platforms", px, cy, pw);
        if (ui.button("music:spotify", px, cy, pw, 25, "Copy Spotify URL", true)) {
            copy("https://open.spotify.com/");
        }
        cy += 30;
        if (ui.button("music:youtube", px, cy, pw, 25, "Copy YouTube Music URL", false)) {
            copy("https://music.youtube.com/");
        }
        cy += 34;

        cy = ui.section("Music features", px, cy, pw);
        ui.card(px, cy, pw, 67, 8, false);
        ui.text("Playlists and local library", px + 9, cy + 8, Ui.TEXT);
        ui.text("Android media metadata bridge", px + 9, cy + 23, Ui.DIM);
        ui.text("LRC lyrics sync foundation", px + 9, cy + 38, Ui.DIM);
        ui.text("HUD, cover art, themes and fonts", px + 9, cy + 52, Ui.DIM);
        cy += 74;

        ui.card(px, cy, pw, 44, 8, false);
        ui.text("Bridge endpoint", px + 9, cy + 7, Ui.TEXT);
        ui.paragraph("config/nebula/music-bridge.json — set endpoint to your Android companion bridge.", px + 9, cy + 21, pw - 18, Ui.DIM);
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
