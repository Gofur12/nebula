package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/** Lyrics presentation controls. Music providers are connected in a later integration stage. */
public final class LyricsPage {
    private LyricsPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:lyrics";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14, cy = top + 2;
        NebulaConfig c = ui.cfg;

        ui.card(px, cy, pw, 58, 9, c.lyricsEnabled);
        ui.text("NEBULA LYRICS", px + 9, cy + 8, Ui.TEXT);
        ui.text(c.lyricsEnabled ? "Lyrics visuals enabled" : "Lyrics visuals disabled", px + 9, cy + 24,
                c.lyricsEnabled ? Ui.OK : Ui.DIM);
        boolean enabled = ui.toggle("lyrics:enabled", px + pw - 34, cy + 18, c.lyricsEnabled);
        if (enabled != c.lyricsEnabled) { c.lyricsEnabled = enabled; save(c); }
        cy += 66;

        cy = ui.section("Music providers", px, cy, pw);
        ui.card(px, cy, pw, 48, 7, false);
        ui.text("Spotify", px + 8, cy + 7, Ui.TEXT);
        ui.text("Integration not connected yet", px + 8, cy + 23, Ui.DIM);
        ui.chip("Planned", px + pw - 55, cy + 16, false);
        cy += 53;
        ui.card(px, cy, pw, 48, 7, false);
        ui.text("YouTube Music", px + 8, cy + 7, Ui.TEXT);
        ui.text("Integration not connected yet", px + 8, cy + 23, Ui.DIM);
        ui.chip("Planned", px + pw - 55, cy + 16, false);
        cy += 58;

        cy = ui.section("Lyrics placement", px, cy, pw);
        boolean sky = "sky".equals(c.lyricsPlacement);
        int half = (pw - 6) / 2;
        if (ui.button("lyrics:placement:sky", px, cy, half, 23, "In the Sky", sky)) {
            c.lyricsPlacement = "sky"; save(c);
        }
        if (ui.button("lyrics:placement:camera", px + half + 6, cy, half, 23, "Follow Camera", !sky)) {
            c.lyricsPlacement = "camera"; save(c);
        }
        cy += 31;

        cy = ui.section("Visual style", px, cy, pw);
        String[] styles = {"cinematic", "minimal", "neon", "karaoke"};
        String[] labels = {"Cinematic", "Minimal", "Neon", "Karaoke"};
        for (int i = 0; i < styles.length; i += 2) {
            int yy = cy + (i / 2) * 27;
            if (ui.button("lyrics:style:" + styles[i], px, yy, half, 23, labels[i], c.lyricsStyle.equals(styles[i]))) {
                c.lyricsStyle = styles[i]; save(c);
            }
            if (ui.button("lyrics:style:" + styles[i + 1], px + half + 6, yy, half, 23, labels[i + 1], c.lyricsStyle.equals(styles[i + 1]))) {
                c.lyricsStyle = styles[i + 1]; save(c);
            }
        }
        cy += 60;

        cy = ui.section("Typography", px, cy, pw);
        ui.text("Text size  ·  " + c.lyricsScale + "%", px + 2, cy, Ui.DIM);
        int v = ui.slider("lyrics:scale", px + 2, cy + 14, pw - 4, c.lyricsScale, 50, 200);
        if (v != c.lyricsScale) { c.lyricsScale = v; save(c); }
        cy += 39;
        ui.text("Opacity  ·  " + c.lyricsOpacity + "%", px + 2, cy, Ui.DIM);
        v = ui.slider("lyrics:opacity", px + 2, cy + 14, pw - 4, c.lyricsOpacity, 0, 100);
        if (v != c.lyricsOpacity) { c.lyricsOpacity = v; save(c); }
        cy += 39;
        ui.text("Line spacing  ·  " + c.lyricsLineSpacing + "%", px + 2, cy, Ui.DIM);
        v = ui.slider("lyrics:spacing", px + 2, cy + 14, pw - 4, c.lyricsLineSpacing, 70, 160);
        if (v != c.lyricsLineSpacing) { c.lyricsLineSpacing = v; save(c); }
        cy += 40;

        cy = ui.section("Position", px, cy, pw);
        ui.text("Vertical offset  ·  " + c.lyricsYOffset, px + 2, cy, Ui.DIM);
        v = ui.slider("lyrics:yoffset", px + 2, cy + 14, pw - 4, c.lyricsYOffset, -100, 100);
        if (v != c.lyricsYOffset) { c.lyricsYOffset = v; save(c); }
        cy += 31;

        ui.paragraph("This first stage adds the module page and saved visual controls. Playback, account linking and timestamp-synced lyrics are not active yet.", px + 2, cy + 3, pw - 4, Ui.DIM);
        cy += 42;
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static void save(NebulaConfig config) {
        if (config.autoSave) NebulaConfig.save();
    }
}
