package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * Entry point for the separately installed Nebula Music mod.
 *
 * Keep the music implementation in its own mod for now; this page is only a
 * navigation hub and deliberately has no duplicate media/player runtime.
 */
public final class MusicHubPage {
    private static final String MUSIC_MOD_ID = "lyricszymu";
    private static final String MUSIC_SCREEN = "Dev.lyricszymu.gui.LyricsZymuScreen";
    private static final String PLAYER_SCREEN = "Dev.lyricszymu.gui.PlayerScreen";

    private MusicHubPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:music-hub";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;
        boolean installed = FabricLoader.getInstance().isModLoaded(MUSIC_MOD_ID);

        ui.card(px, cy, pw, 58, 10, true);
        ui.text("NEBULA MUSIC", px + 10, cy + 9, Ui.TEXT);
        ui.text("Lyrics, playback and music services", px + 10, cy + 25, Ui.DIM);
        ui.chip(installed ? "Installed" : "Not installed", px + 10, cy + 39, installed);
        cy += 66;

        cy = ui.section("Music services", px, cy, pw);
        cy = serviceRow(ui, px, cy, pw, "Lyrics", "Synchronized in-game lyrics");
        cy = serviceRow(ui, px, cy, pw, "YouTube Music", "Browse and play through Nebula Music");
        cy = serviceRow(ui, px, cy, pw, "Spotify", "Connect and control Spotify playback");
        cy += 5;

        if (installed) {
            if (ui.button("music:open", px, cy, pw, 24, "Open Nebula Music", true)) {
                openScreen(MUSIC_SCREEN, st, "Nebula Music");
            }
            cy += 30;
            if (ui.button("music:player", px, cy, pw, 22, "Open Music Player", false)) {
                openScreen(PLAYER_SCREEN, st, "Music Player");
            }
            cy += 28;
            cy = ui.paragraph("Nebula Music runs as its own mod. This hub opens its existing screens; it does not register another player or duplicate its media services.",
                    px + 2, cy + 4, pw - 4, Ui.DIM);
        } else {
            ui.card(px, cy, pw, 62, 8, false);
            ui.text("Nebula Music mod was not detected.", px + 8, cy + 8, Ui.TEXT);
            ui.paragraph("Install the Nebula Music (mod ID: lyricszymu) jar alongside Nebula Client, then reopen this page.",
                    px + 8, cy + 23, pw - 16, Ui.DIM);
            cy += 68;
        }

        ui.endScroll(id, x, y, w, h, cy + 4);
    }

    private static int serviceRow(Ui ui, int x, int y, int w, String name, String detail) {
        ui.card(x, y, w, 30, 7, false);
        ui.text(name, x + 8, y + 5, Ui.TEXT);
        ui.text(ui.fit(detail, w - 16), x + 8, y + 17, Ui.DIM);
        return y + 34;
    }

    private static void openScreen(String className, UiState st, String label) {
        try {
            Class<?> screenClass = Class.forName(className);
            Object instance = screenClass.getDeclaredConstructor().newInstance();
            if (!(instance instanceof Screen screen)) {
                st.toast(label + " screen is incompatible", true);
                return;
            }
            Minecraft.getInstance().setScreen(screen);
        } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
            st.toast("Could not open " + label + ": " + e.getClass().getSimpleName(), true);
        }
    }
}
