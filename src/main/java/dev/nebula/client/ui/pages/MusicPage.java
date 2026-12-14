package dev.nebula.client.ui.pages;

import dev.nebula.client.music.model.NowPlaying;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;

/**
 * Nebula-native presentation entry for the integrated LyricsZymu feature set.
 *
 * <p>This page intentionally owns presentation state only. Provider calls,
 * playback commands, lyric polling and persistence remain behind the music
 * subsystem adapters; the page never fabricates a connected player.</p>
 */
public final class MusicPage {
    private static final String[] TABS = {
            "Lyrics", "Style Lyrics", "YouTube Music", "Spotify", "Music Player", "Local Music", "Queue", "Playlist"
    };

    private MusicPage() {
    }

    public static void render(Ui ui, UiState state, int x, int y, int w, int h) {
        String scrollId = "scroll:music";
        int top = ui.beginScroll(scrollId, x, y, w, h);
        int px = x + 4;
        int pw = Math.max(80, w - 14);

        if (pw >= 620) {
            int gap = 8;
            int playerW = Math.max(150, (pw - gap) * 30 / 100);
            int contentX = px + playerW + gap;
            int contentW = Math.max(120, pw - playerW - gap);
            int bottomLeft = renderNowPlayingPanel(ui, px, top + 2, playerW);
            int bottomRight = renderMusicContent(ui, state, contentX, top + 2, contentW);
            ui.endScroll(scrollId, x, y, w, h, Math.max(bottomLeft, bottomRight) + 12);
            return;
        }

        int cy = renderNowPlayingPanel(ui, px, top + 2, pw);
        int contentBottom = renderMusicContent(ui, state, px, cy + 5, pw);
        ui.endScroll(scrollId, x, y, w, h, contentBottom + 12);
    }

    private static int renderNowPlayingPanel(Ui ui, int x, int y, int w) {
        boolean runtimeActive = dev.nebula.client.NebulaClient.isMusicRuntimeActive();
        boolean runtimeConfigured = dev.nebula.client.NebulaClient.isMusicRuntimeConfigured();
        String runtimeLabel = runtimeActive ? "Connected" : runtimeConfigured ? "Starting" : "Not connected";
        NowPlaying nowPlaying = dev.nebula.client.NebulaClient.musicSnapshot();
        var activeArtwork = dev.nebula.client.NebulaClient.musicArtwork();
        ui.card(x, y, w, 66, 9, true);
        dev.nebula.client.music.MusicArtworkTextureCache.render(
                ui.g, activeArtwork, x + 7, y + 7, 52, 52);
        int textX = x + 66;
        int textW = Math.max(40, w - 76);
        String nowTitle = nowPlaying.hasTrack() ? nowPlaying.title : "Nothing playing";
        String nowArtist = nowPlaying.hasTrack()
                ? (nowPlaying.artist.isBlank() ? nowPlaying.sourceApp : nowPlaying.artist)
                : "Start a song from YouTube Music or Spotify";
        ui.text(ui.fit(nowTitle, textW), textX, y + 12, Ui.TEXT);
        ui.text(ui.fit(nowArtist, textW), textX, y + 29, Ui.DIM);
        ui.chip(runtimeLabel, textX, y + 45, runtimeActive);
        if (nowPlaying.hasTrack() && nowPlaying.durationMs > 0L) {
            long position = nowPlaying.progressNow(0);
            int barX = x + 7;
            int barY = y + 62;
            int barW = Math.max(20, w - 14);
            ui.g.fill(barX, barY, barX + barW, barY + 2, 0x665F5870);
            int filled = (int) (barW * Math.min(1.0,
                    Math.max(0.0, position / (double) nowPlaying.durationMs)));
            if (filled > 0) ui.g.fill(barX, barY, barX + filled, barY + 2, ui.accent());
        }
        return y + 72;
    }

    private static int renderMusicContent(Ui ui, UiState state, int x, int y, int w) {
        int cy = ui.section("Music features", x, y, w);
        int gap = 3;
        int columns = w >= 500 ? TABS.length : 4;
        int tabW = Math.max(48, (w - gap * (columns - 1)) / columns);
        int tabRows = (TABS.length + columns - 1) / columns;
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + (i % columns) * (tabW + gap);
            int ty = cy + (i / columns) * 27;
            if (ui.button("music:tab:" + i, tx, ty, tabW, 24,
                    compactLabel(TABS[i]), state.musicHubTab == i)) {
                state.musicHubTab = i;
            }
        }
        cy += tabRows * 27 + 5;
        boolean runtimeActive = dev.nebula.client.NebulaClient.isMusicRuntimeActive();
        boolean runtimeConfigured = dev.nebula.client.NebulaClient.isMusicRuntimeConfigured();
        return switch (Math.max(0, Math.min(TABS.length - 1, state.musicHubTab))) {
            case 0 -> lyrics(ui, x, cy, w, runtimeActive);
            case 1 -> styles(ui, x, cy, w);
            case 2 -> youtube(ui, state, x, cy, w, runtimeActive);
            case 3 -> spotify(ui, state, x, cy, w, runtimeConfigured);
            case 4 -> player(ui, state, x, cy, w, runtimeActive);
            case 5 -> localMusic(ui, state, x, cy, w);
            case 6 -> queue(ui, state, x, cy, w);
            case 7 -> playlists(ui, state, x, cy, w);
            default -> throw new IllegalStateException("Unknown music tab");
        };
    }

    private static String compactLabel(String label) {
        return switch (label) {
            case "Style Lyrics" -> "Styles";
            case "YouTube Music" -> "YT Music";
            case "Music Player" -> "Player";
            case "Local Music" -> "Local";
            case "Playlist" -> "Lists";
            default -> label;
        };
    }

    private static int lyrics(Ui ui, int x, int y, int w, boolean runtimeActive) {
        statusCard(ui, x, y, w, "LYRICS", "Synchronized lyrics",
                runtimeActive ? "Waiting for timed lines from the active track." : "Connect a music backend before synchronized lyrics can appear.");
        int cy = y + 75;
        var lyricConfig = ui.cfg.lyricsZymu;
        boolean overlayEnabled = lyricConfig.enabled && lyricConfig.lyricsShown();
        ui.card(x, cy, w, 24, 7, false);
        ui.text("In-game lyrics overlay", x + 8, cy + 7, Ui.TEXT);
        boolean nextOverlayEnabled = ui.toggle("music:lyrics:overlay", x + w - 29, cy + 6, overlayEnabled);
        if (nextOverlayEnabled != overlayEnabled) {
            lyricConfig.enabled = nextOverlayEnabled;
            lyricConfig.lyricsOn = nextOverlayEnabled;
            lyricConfig.showLyrics = nextOverlayEnabled;
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 30;
        cy = ui.section("Lyrics data", x, cy, w);
        NowPlaying snapshot = dev.nebula.client.NebulaClient.musicSnapshot();
        String track = snapshot.hasTrack() ? snapshot.title + " · " + snapshot.artist : "Waiting for player connection";
        cy = row(ui, x, cy, w, "Current track", ui.fit(track, Math.max(45, w - 100)));
        cy = row(ui, x, cy, w, "Timed lines", snapshot.lines.size() + " lines · " + snapshot.lyricsState);
        long progress = snapshot.progressNow(0);
        int line = snapshot.lineIndex(progress);
        String currentLine = line >= 0 ? snapshot.lines.get(line).text() : "Waiting for synchronized line";
        cy = row(ui, x, cy, w, "Current lyric", ui.fit(currentLine, Math.max(45, w - 100)));
        if (line >= 0) {
            cy = ui.section("Karaoke", x, cy + 2, w);
            cy = renderKaraokeLine(ui, snapshot, line, progress, x + 2, cy, w - 8);
        }
        cy = ui.paragraph("Snapshots are read-only. Provider objects and lyric fetching remain owned by the installed backend.",
                x + 2, cy + 4, w - 4, Ui.DIM);
            return cy;
    }

    /**
     * Draws the active source-synchronized lyric line word by word. The current
     * word is clipped by its exact start/end progress, so the fill advances
     * smoothly without creating a second lyric clock or renderer.
     */
    private static int renderKaraokeLine(Ui ui, NowPlaying snapshot, int lineIndex,
                                         long progress, int x, int y, int maxWidth) {
        NowPlaying.Line line = snapshot.lines.get(lineIndex);
        String[] words = line.words();
        if (words.length == 0) {
            words = line.text().trim().isEmpty() ? new String[0] : line.text().trim().split("\\s+");
        }
        if (words.length == 0) {
            return y;
        }

        float position = snapshot.wordPosition(lineIndex, progress);
        int activeWord = position < 0.0F ? -1 : (int) Math.floor(position);
        float activeFraction = activeWord < 0 ? 0.0F
                : Math.max(0.0F, Math.min(1.0F, position - activeWord));
        int cursorX = x;
        int lineY = y;
        int lineHeight = ui.th() + 3;
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            int wordWidth = ui.tw(word);
            int spacing = i + 1 < words.length ? ui.tw(" ") : 0;
            if (cursorX > x && cursorX + wordWidth > x + maxWidth) {
                cursorX = x;
                lineY += lineHeight;
            }

            int color = i < activeWord ? 0xFFBFA7F5
                    : i == activeWord ? Ui.DIM : Ui.TEXT;
            ui.text(word, cursorX, lineY, color);
            if (i == activeWord && activeFraction > 0.0F) {
                int targetWidth = Math.round(wordWidth * activeFraction);
                int low = 0;
                int high = word.length();
                while (low < high) {
                    int mid = (low + high + 1) >>> 1;
                    if (ui.tw(word.substring(0, mid)) <= targetWidth) low = mid;
                    else high = mid - 1;
                }
                if (low > 0) ui.text(word.substring(0, low), cursorX, lineY, ui.accent());
            }
            cursorX += wordWidth + spacing;
        }
        return lineY + lineHeight;
    }

    /** Small live typography specimen; intentionally uses Nebula's existing GUI draw path. */
    private static void drawStylePreview(Ui ui,
            dev.nebula.client.music.lyrics.LyricsStyleSettings.Style style,
            int x, int y, int width, boolean active) {
        int accent = active ? ui.accent() : 0xFFB98AEF;
        int soft = active ? 0xFFEDE2FF : 0xFFB9B0C9;
        int mid = x + width / 2;
        String specimen = switch (style) {
            case KINETIC -> "MOVE  WITH  BEAT";
            case SKY -> "✦ above the sky";
            case FLOATING, AIR -> "drift away";
            case SCREEN -> "SCREEN / TYPE";
            case WALL, WORLD -> "IN YOUR WORLD";
            case WORLD_3D -> "DEPTH  3D";
            case COLLAGE_POP -> "CUT! PASTE!";
            case SPARKLE_DRIFT -> "✧ stardust ✧";
            case STICKER_PULSE -> "✿ lovely ✿";
            case CINEMATIC -> "C I N E M A";
            case TYPEWRITER -> "writing...";
            case VERTICAL -> "V E R T I C A L";
            case SPLIT -> "THIS / THAT";
            case MASK_REVEAL -> "REVEAL ▰▰▱";
            case STACKED -> "ONE MORE LINE";
            case MINIMAL -> "just words";
            case GLITCH -> "GL!TCH_01";
        };
        switch (style) {
            case KINETIC -> {
                ui.g.fill(x + 2, y + 2, x + width - 2, y + 4, accent);
                ui.textScaled("MOVE", x + width / 4, y + 8, 0.78f, soft);
                ui.textScaled("BEAT", x + width * 3 / 4, y + 5, 1.08f, accent);
            }
            case WORLD_3D, WORLD, WALL -> {
                ui.g.fill(x + 3, y + 3, x + width - 3, y + 21, 0x552C1B49);
                ui.g.fill(x + 6, y + 6, x + width - 6, y + 8, accent);
                ui.textScaled(specimen, mid + 2, y + 8, 0.78f, 0xFF715A9A);
                ui.textScaled(specimen, mid, y + 6, 0.78f, soft);
            }
            case GLITCH -> {
                ui.textScaled(specimen, mid - 1, y + 7, 0.72f, 0xFF61DFF4);
                ui.textScaled(specimen, mid + 1, y + 9, 0.72f, 0xFFFF72B8);
                ui.textScaled(specimen, mid, y + 8, 0.72f, soft);
            }
            case VERTICAL -> {
                ui.g.fill(mid - 1, y + 2, mid + 1, y + 23, accent);
                ui.textScaled("V E R T", mid, y + 8, 0.58f, soft);
            }
            case SPLIT -> {
                ui.g.fill(x + 3, y + 3, mid - 3, y + 20, 0x553D285C);
                ui.g.fill(mid + 3, y + 3, x + width - 3, y + 20, 0x553D285C);
                ui.textScaled("THIS", x + width / 4, y + 8, 0.72f, accent);
                ui.textScaled("THAT", x + width * 3 / 4, y + 11, 0.72f, soft);
            }
            case MASK_REVEAL -> {
                ui.g.fill(x + 4, y + 4, x + width - 4, y + 19, 0x553D285C);
                ui.g.fill(x + 4, y + 18, x + width * 3 / 5, y + 20, accent);
                ui.textScaled("REVEAL", mid, y + 8, 0.8f, soft);
            }
            case STACKED -> {
                ui.textScaled("ONE MORE", mid, y + 3, 0.72f, soft);
                ui.textScaled("LINE", mid, y + 13, 0.95f, accent);
            }
            case CINEMATIC -> {
                ui.g.fill(x + 4, y + 3, x + width - 4, y + 5, accent);
                ui.textScaled(specimen, mid, y + 8, 0.68f, soft);
                ui.g.fill(x + 4, y + 20, x + width - 4, y + 22, accent);
            }
            case SPARKLE_DRIFT, STICKER_PULSE -> {
                ui.textScaled(specimen, mid, y + 8, 0.78f, accent);
                ui.textScaled("✦", x + 8, y + 2, 0.55f, soft);
                ui.textScaled("✧", x + width - 8, y + 15, 0.55f, soft);
            }
            default -> {
                ui.textScaled(specimen, mid, y + 8,
                        style == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.MINIMAL ? 0.72f : 0.82f,
                        style == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.MINIMAL ? soft : accent);
                if (style == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.TYPEWRITER) {
                    ui.g.fill(x + width - 12, y + 20, x + width - 7, y + 22, accent);
                } else if (style == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.SKY
                        || style == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.FLOATING
                        || style == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.AIR) {
                    ui.g.fill(x + 5, y + 20, x + width - 5, y + 21, 0x557F62B7);
                }
            }
        }
    }

    private static int styles(Ui ui, int x, int y, int w) {
        var cfg = ui.cfg;
        statusCard(ui, x, y, w, "STYLE LYRICS", "Typography studio",
                "Pilih gaya teks, lihat preview langsung, lalu atur posisi dan intensitas.");
        int cy = y + 75;
        cy = ui.section("Typography presets", x, cy, w);
        var styles = dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.values();
        var selected = dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.fromSourceName(cfg.lyricsStyle);
        int gap = 6;
        int tileW = Math.max(48, (w - gap) / 2);
        int tileH = 56;
        for (int i = 0; i < styles.length; i += 2) {
            for (int col = 0; col < 2 && i + col < styles.length; col++) {
                var style = styles[i + col];
                int tx = x + col * (tileW + gap);
                boolean active = style == selected;
                ui.card(tx, cy, tileW, tileH, 8, active);
                boolean picked = ui.button("music:style:pick:" + style.name(),
                        tx, cy, tileW, tileH, "", false);
                drawStylePreview(ui, style, tx + 5, cy + 4, tileW - 10, active);
                String name = style.name().replace('_', ' ');
                ui.text(ui.fit(name, tileW - 14), tx + 7, cy + 39,
                        active ? ui.accent() : Ui.DIM);
                if (picked) {
                    cfg.lyricsStyle = style.name();
                    dev.nebula.client.config.NebulaConfig.save();
                }
            }
            cy += tileH + 5;
        }

        cy = ui.section("Placement and typography", x, cy + 2, w);
        ui.text("Position", x + 2, cy + 3, Ui.TEXT);
        if (ui.button("music:style:position", x + w - 126, cy - 2, 124, 23, cfg.lyricsPosition.replace('_', ' '), false)) {
            var positions = dev.nebula.client.music.lyrics.LyricsStyleSettings.Position.values();
            int index = dev.nebula.client.music.lyrics.LyricsStyleSettings.Position.valueOf(cfg.lyricsPosition).ordinal();
            cfg.lyricsPosition = positions[(index + 1) % positions.length].name();
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 27;
        ui.text("Size  " + cfg.lyricsScale + "%", x + 2, cy + 1, Ui.DIM);
        int nextScale = ui.slider("music:style:scale", x + 88, cy, Math.max(45, w - 94), cfg.lyricsScale, 50, 250);
        if (nextScale != cfg.lyricsScale) { cfg.lyricsScale = nextScale; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        ui.text("Opacity  " + cfg.lyricsOpacity + "%", x + 2, cy + 1, Ui.DIM);
        int nextOpacity = ui.slider("music:style:opacity", x + 88, cy, Math.max(45, w - 94), cfg.lyricsOpacity, 0, 100);
        if (nextOpacity != cfg.lyricsOpacity) { cfg.lyricsOpacity = nextOpacity; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        ui.text("Glow  " + cfg.lyricsGlow + "%", x + 2, cy + 1, Ui.DIM);
        int nextGlow = ui.slider("music:style:glow", x + 88, cy, Math.max(45, w - 94), cfg.lyricsGlow, 0, 100);
        if (nextGlow != cfg.lyricsGlow) { cfg.lyricsGlow = nextGlow; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 24;
        boolean animated = ui.toggle("music:style:animated", x + w - 28, cy + 1, cfg.lyricsAnimated);
        ui.text("Animated transitions", x + 2, cy, Ui.TEXT);
        if (animated != cfg.lyricsAnimated) { cfg.lyricsAnimated = animated; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 22;
        boolean effects = ui.toggle("music:style:effects", x + w - 28, cy + 1, cfg.lyricsExtraEffects);
        ui.text("Particles and visual accents", x + 2, cy, Ui.TEXT);
        if (effects != cfg.lyricsExtraEffects) { cfg.lyricsExtraEffects = effects; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 25;
        var zymu = cfg.lyricsZymu;
        if (zymu == null) {
            zymu = new Dev.lyricszymu.config.LZConfig();
            cfg.lyricsZymu = zymu;
        }
        cy = ui.section("Animation", x, cy + 2, w);
        int optionW = Math.max(48, (w - 6) / 2);
        ui.text("Appear", x + 2, cy + 3, Ui.TEXT);
        if (ui.button("music:style:appear", x + w - optionW, cy - 2, optionW, 23,
                zymu.enterAnim.name().replace('_', ' '), false)) {
            var options = Dev.lyricszymu.config.LZConfig.EnterAnim.values();
            zymu.enterAnim = options[(zymu.enterAnim.ordinal() + 1) % options.length];
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 27;
        ui.text("Disappear", x + 2, cy + 3, Ui.TEXT);
        if (ui.button("music:style:disappear", x + w - optionW, cy - 2, optionW, 23,
                zymu.exitAnim.name().replace('_', ' '), false)) {
            var options = Dev.lyricszymu.config.LZConfig.ExitAnim.values();
            zymu.exitAnim = options[(zymu.exitAnim.ordinal() + 1) % options.length];
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 27;
        ui.text("Animation speed  " + String.format(java.util.Locale.ROOT, "%.2fx", zymu.animSpeed), x + 2, cy + 1, Ui.DIM);
        int speed = ui.slider("music:style:speed", x + 112, cy, Math.max(40, w - 118),
                Math.round(zymu.animSpeed * 100), 25, 300);
        if (speed != Math.round(zymu.animSpeed * 100)) {
            zymu.animSpeed = speed / 100.0F;
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 23;
        ui.text("Lines at once  " + zymu.maxLines, x + 2, cy + 1, Ui.DIM);
        int lines = ui.slider("music:style:lines", x + 112, cy, Math.max(40, w - 118), zymu.maxLines, 1, 8);
        if (lines != zymu.maxLines) { zymu.maxLines = lines; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 25;

        cy = ui.section("Lyric sync offset", x, cy + 2, w);
        int offset = zymu.lyricOffsetMs;
        int buttonGap = 3;
        int offsetW = Math.max(28, (w - buttonGap * 4) / 5);
        int[] changes = {-100, -25, 0, 25, 100};
        String[] labels = {"-100", "-25", offset + " ms", "+25", "+100"};
        for (int i = 0; i < changes.length; i++) {
            if (ui.button("music:style:offset:" + i, x + i * (offsetW + buttonGap), cy,
                    offsetW, 22, labels[i], i == 2)) {
                zymu.lyricOffsetMs = i == 2 ? 0 : Math.max(-5000, Math.min(5000, offset + changes[i]));
                dev.nebula.client.config.NebulaConfig.save();
            }
        }
        cy += 27;

        cy = ui.section("Advanced", x, cy + 2, w);
        boolean underground = ui.toggle("music:style:underground", x + w - 28, cy + 1, zymu.showUnderground);
        ui.text("Show lyrics through blocks", x + 2, cy, Ui.TEXT);
        if (underground != zymu.showUnderground) { zymu.showUnderground = underground; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        boolean notes = ui.toggle("music:style:notes", x + w - 28, cy + 1, zymu.musicNotes);
        ui.text("Music notes for instrumental parts", x + 2, cy, Ui.TEXT);
        if (notes != zymu.musicNotes) { zymu.musicNotes = notes; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        ui.text("World 3D layout", x + 2, cy + 3, Ui.TEXT);
        if (ui.button("music:style:world-layout", x + w - optionW, cy - 2, optionW, 23,
                zymu.world3dLayout.name().replace('_', ' '), false)) {
            var options = Dev.lyricszymu.config.LZConfig.WorldLyricLayout.values();
            zymu.world3dLayout = options[(zymu.world3dLayout.ordinal() + 1) % options.length];
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 27;
        ui.text("World 3D color", x + 2, cy + 3, Ui.TEXT);
        if (ui.button("music:style:world-color", x + w - optionW, cy - 2, optionW, 23,
                zymu.world3dColorMode.name().replace('_', ' '), false)) {
            var options = Dev.lyricszymu.config.LZConfig.WorldLyricColorMode.values();
            zymu.world3dColorMode = options[(zymu.world3dColorMode.ordinal() + 1) % options.length];
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 27;
        ui.text("World 3D exit", x + 2, cy + 3, Ui.TEXT);
        if (ui.button("music:style:world-exit", x + w - optionW, cy - 2, optionW, 23,
                zymu.world3dExitMode.name().replace('_', ' '), false)) {
            var options = Dev.lyricszymu.config.LZConfig.WorldLyricExitMode.values();
            zymu.world3dExitMode = options[(zymu.world3dExitMode.ordinal() + 1) % options.length];
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 27;
        ui.text("Text opacity  " + Math.round(zymu.textOpacity * 100f) + "%", x + 2, cy + 1, Ui.DIM);
        int textOpacity = ui.slider("music:style:text-opacity", x + 112, cy,
                Math.max(40, w - 118), Math.round(zymu.textOpacity * 100f), 0, 100);
        if (textOpacity != Math.round(zymu.textOpacity * 100f)) {
            zymu.textOpacity = textOpacity / 100.0F;
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 25;
        cy = ui.section("Font family", x, cy + 2, w);
        var fontOptions = dev.nebula.client.font.NebulaFont.values();
        int currentFont = 0;
        for (int i = 0; i < fontOptions.length; i++) if (fontOptions[i].id.equals(zymu.font)) currentFont = i;
        if (ui.button("music:style:font", x, cy, w, 25,
                fontOptions[currentFont].display + "  ›", true)) {
            zymu.font = fontOptions[(currentFont + 1) % fontOptions.length].id;
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 31;
        int shadow = Math.max(0, Math.min(2, zymu.textShadow));
        String[] shadowNames = {"Off", "Soft", "Strong"};
        if (ui.button("music:style:shadow", x, cy, w, 23, "Shadow  ·  " + shadowNames[shadow], false)) {
            zymu.textShadow = (shadow + 1) % 3;
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 27;
        boolean allCaps = ui.toggle("music:style:all-caps", x + w - 28, cy + 1, zymu.allCaps);
        ui.text("All caps", x + 2, cy, Ui.TEXT);
        if (allCaps != zymu.allCaps) { zymu.allCaps = allCaps; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        boolean neon = zymu.textStyle == Dev.lyricszymu.config.LZConfig.TextStyle.NEON;
        if (ui.button("music:style:text-style", x, cy, w, 23, "Text treatment  ·  " + (neon ? "Neon" : "Clean"), false)) {
            zymu.textStyle = neon ? Dev.lyricszymu.config.LZConfig.TextStyle.CLEAN : Dev.lyricszymu.config.LZConfig.TextStyle.NEON;
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 27;

        cy = ui.section("Color presets", x, cy + 2, w);
        String[] paletteNames = {"Lavender", "Galaxy", "Aurora", "Neon Pink", "Ice Blue", "Sunset", "Sakura", "Matrix"};
        String[] paletteIds = {"lavender", "galaxy", "aurora", "neon_pink", "ice_blue", "sunset", "sakura", "matrix"};
        int[] paletteMain = {0xFFF4EFFF, 0xFFE6D8FF, 0xFFE8FFF6, 0xFFFFEAF6, 0xFFEAF8FF, 0xFFFFF0E4, 0xFFFFEAF2, 0xFFE7FFE9};
        int[] paletteAccent = {0xFFB56CFF, 0xFF8D63FF, 0xFF39D6A0, 0xFFFF4FA3, 0xFF55C7FF, 0xFFFF9A55, 0xFFFF83B7, 0xFF43D17D};
        int[] paletteGlow = {0xFF8A4DFF, 0xFF5A35D6, 0xFF24B88A, 0xFFFF2D91, 0xFF318DFF, 0xFFFF5E45, 0xFFFF5E9C, 0xFF00A84F};
        int paletteW = Math.max(48, (w - 6) / 2);
        for (int i = 0; i < paletteNames.length; i += 2) {
            for (int col = 0; col < 2; col++) {
                int index = i + col;
                int tx = x + col * (paletteW + 6);
                if (ui.button("music:style:palette:" + paletteIds[index], tx, cy, paletteW, 23,
                        "●  " + paletteNames[index], false)) {
                    zymu.theme = paletteIds[index];
                    zymu.customTheme = true;
                    zymu.customMain = paletteMain[index];
                    zymu.customA = paletteAccent[index];
                    zymu.customB = paletteGlow[index];
                    dev.nebula.client.config.NebulaConfig.save();
                }
            }
            cy += 27;
        }
        boolean customColors = ui.toggle("music:style:custom-colors", x + w - 28, cy + 1, zymu.customTheme);
        ui.text("Use custom colors", x + 2, cy, Ui.TEXT);
        if (customColors != zymu.customTheme) { zymu.customTheme = customColors; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 24;
        ui.text("Letter hue  " + hueFromRgb(zymu.customMain) + "°", x + 2, cy + 1, Ui.DIM);
        int letterHue = ui.slider("music:style:letter-hue", x + 104, cy, Math.max(40, w - 110), hueFromRgb(zymu.customMain), 0, 359);
        if (letterHue != hueFromRgb(zymu.customMain)) { zymu.customMain = hueColor(letterHue, 0.20f, 1f); zymu.customTheme = true; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        ui.text("Glow hue  " + hueFromRgb(zymu.customA) + "°", x + 2, cy + 1, Ui.DIM);
        int glowHue = ui.slider("music:style:glow-hue", x + 104, cy, Math.max(40, w - 110), hueFromRgb(zymu.customA), 0, 359);
        if (glowHue != hueFromRgb(zymu.customA)) { zymu.customA = hueColor(glowHue, 0.70f, 1f); zymu.customTheme = true; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        ui.text("Glow 2 hue  " + hueFromRgb(zymu.customB) + "°", x + 2, cy + 1, Ui.DIM);
        int glow2Hue = ui.slider("music:style:glow2-hue", x + 104, cy, Math.max(40, w - 110), hueFromRgb(zymu.customB), 0, 359);
        if (glow2Hue != hueFromRgb(zymu.customB)) { zymu.customB = hueColor(glow2Hue, 0.80f, 1f); zymu.customTheme = true; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        boolean beatGlow = ui.toggle("music:style:beat-glow", x + w - 28, cy + 1, zymu.beatGlow);
        ui.text("Glow reacts to lyric timing", x + 2, cy, Ui.TEXT);
        if (beatGlow != zymu.beatGlow) { zymu.beatGlow = beatGlow; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        boolean twoColor = ui.toggle("music:style:two-color", x + w - 28, cy + 1, zymu.twoColor);
        ui.text("Two-color lyric gradient", x + 2, cy, Ui.TEXT);
        if (twoColor != zymu.twoColor) { zymu.twoColor = twoColor; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        ui.text("Gradient strength  " + Math.round(zymu.twoColorStrength * 100f) + "%", x + 2, cy + 1, Ui.DIM);
        int gradientStrength = ui.slider("music:style:gradient-strength", x + 124, cy,
                Math.max(40, w - 130), Math.round(zymu.twoColorStrength * 100f), 0, 100);
        if (gradientStrength != Math.round(zymu.twoColorStrength * 100f)) {
            zymu.twoColorStrength = gradientStrength / 100.0F;
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 25;
        boolean varySizes = ui.toggle("music:style:vary-sizes", x + w - 28, cy + 1, zymu.varySizes);
        ui.text("Vary word sizes", x + 2, cy, Ui.TEXT);
        if (varySizes != zymu.varySizes) { zymu.varySizes = varySizes; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        boolean arcLayout = ui.toggle("music:style:arc-layout", x + w - 28, cy + 1, zymu.arcLayout);
        ui.text("Arc typography layout", x + 2, cy, Ui.TEXT);
        if (arcLayout != zymu.arcLayout) { zymu.arcLayout = arcLayout; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        boolean followCamera = ui.toggle("music:style:follow-camera", x + w - 28, cy + 1, zymu.world3dFollowCamera);
        ui.text("World 3D follows camera", x + 2, cy, Ui.TEXT);
        if (followCamera != zymu.world3dFollowCamera) { zymu.world3dFollowCamera = followCamera; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 23;
        boolean glowEnabled = ui.toggle("music:style:source-glow", x + w - 28, cy + 1, zymu.glow);
        ui.text("Enable glow", x + 2, cy, Ui.TEXT);
        if (glowEnabled != zymu.glow) { zymu.glow = glowEnabled; dev.nebula.client.config.NebulaConfig.save(); }
        cy += 24;
        cy = ui.paragraph("Preset previews are rendered natively. Word timing stays synchronized to the single active player; true world-space 3D remains a separate renderer task.",
                x + 2, cy, w - 4, Ui.DIM);
        return cy;
    }

    private static int youtube(Ui ui, UiState state, int x, int y, int w, boolean runtimeActive) {
        boolean catalogReady = dev.nebula.client.NebulaClient.hasYouTubeMusicCatalogBackend();
        statusCard(ui, x, y, w, "YOUTUBE MUSIC", "Search the source catalog",
                catalogReady ? "Uses LyricsZymu's existing YouTube Music search and player."
                        : "YouTube Music source runtime is not loaded in this JAR.");
        int cy = y + 75;
        cy = ui.section("Search catalog", x, cy, w);
        StringBuilder query = ui.textField("music:yt:query", x, cy, Math.max(45, w - 72), 25,
                "Search songs, artists, albums…");
        if (ui.button("music:yt:search", x + w - 66, cy, 66, 25, "Search", true)) {
            state.musicYouTubeVisibleCount = 8;
            dev.nebula.client.NebulaClient.searchYouTubeMusic(query.toString());
        }
        cy += 31;
        if (!catalogReady) {
            cy = row(ui, x, cy, w, "Search", "Waiting for LyricsZymu runtime");
        cy = ui.paragraph("No parallel player or provider client is created by this page.",
                    x + 2, cy + 4, w - 4, Ui.DIM);
            return cy;
        }

        var catalog = dev.nebula.client.NebulaClient.youtubeMusicCatalog();
        cy = row(ui, x, cy, w, "Status", catalog.loading() ? "Searching…" : catalog.status());
        // Keep the first page compact on mobile; the existing vertical scroll and
        // explicit show-more action expose the rest without flooding the whole Hub.
        int shown = Math.min(catalog.items().size(), Math.max(8, state.musicYouTubeVisibleCount));
        if (catalog.items().isEmpty()) {
            cy = row(ui, x, cy, w, "Results", catalog.loading() ? "Loading catalog…" : "No results yet");
        } else {
            cy = ui.section("Results", x, cy + 2, w);
            int actionW = Math.max(36, Math.min(48, w / 6));
            int textW = Math.max(35, w - actionW * 2 - 56);
            for (int i = 0; i < shown; i++) {
                var item = catalog.items().get(i);
                ui.card(x, cy, w, 40, 7, false);
                if (!dev.nebula.client.ui.render.Draw.culled(cy, 40)) {
                    dev.nebula.client.music.CatalogArtworkTextureCache.render(
                            ui.g, item.artworkUri(), x + 5, cy + 4, 32);
                }
                ui.text(ui.fit(item.title(), textW), x + 43, cy + 7, Ui.TEXT);
                ui.text(ui.fit(item.subtitle(), textW), x + 43, cy + 22, Ui.DIM);
                if (ui.button("music:yt:play:" + i, x + w - actionW * 2 - 5, cy + 9,
                        actionW, 22, "Play", false)) {
                    dev.nebula.client.NebulaClient.playYouTubeMusicResult(i);
                }
                if (ui.button("music:yt:queue:" + i, x + w - actionW - 2, cy + 9,
                        actionW, 22, "Queue", false)) {
                    dev.nebula.client.NebulaClient.queueYouTubeMusicResult(i);
                }
                cy += 44;
            }
        }
        if (catalog.items().size() > shown
                && ui.button("music:yt:show-loaded", x, cy + 2, w, 23, "Show more loaded results", false)) {
            state.musicYouTubeVisibleCount = Math.min(catalog.items().size(), shown + 8);
        }
        if (catalog.items().size() > shown) cy += 27;
        if (catalog.hasMore() && ui.button("music:yt:more", x, cy + 2, w, 23, "Load more from YouTube Music", false)) {
            dev.nebula.client.NebulaClient.loadMoreYouTubeMusic();
            state.musicYouTubeVisibleCount = shown + 8;
        }
        cy = ui.paragraph("Search results are copied to immutable Nebula metadata. Playback stays in LyricsZymu.",
                x + 2, cy + 30, w - 4, Ui.DIM);
            return cy;
    }

    private static int spotify(Ui ui, UiState state, int x, int y, int w, boolean runtimeConfigured) {
        boolean sourceReady = dev.nebula.client.NebulaClient.hasLyricsZymuSpotifyBackend();
        boolean connected = dev.nebula.client.NebulaClient.spotifyConnected();
        statusCard(ui, x, y, w, "SPOTIFY", "Account and catalog",
                sourceReady ? connected ? "Connected to the source-owned Spotify session."
                        : "Source bridge ready · Spotify login required."
                        : "LyricsZymu Spotify runtime is not loaded in this JAR.");
        int cy = y + 75;
        if (!sourceReady) {
            cy = row(ui, x, cy, w, "Runtime", "Waiting for SpotifyWeb source classes");
        cy = ui.paragraph("Nebula will reuse LyricsZymu's OAuth session and Spotify API. No second token store or player is created.",
                    x + 2, cy + 4, w - 4, Ui.DIM);
            return cy;
        }

        if (!connected) {
            cy = ui.section("Connect account", x, cy, w);
            StringBuilder clientId = ui.textField("music:spotify:client-id", x, cy,
                    Math.max(45, w - 78), 25, "Spotify application Client ID");
            if (ui.button("music:spotify:connect", x + w - 72, cy, 72, 25, "Connect", true)) {
                String enteredId = clientId.toString().trim();
                String selectedId = enteredId.isEmpty()
                        ? dev.nebula.client.NebulaClient.spotifyClientId() : enteredId;
                dev.nebula.client.NebulaClient.spotifyConnect(selectedId);
            }
            cy += 31;
            String loginState = dev.nebula.client.NebulaClient.spotifyState();
            String message = dev.nebula.client.NebulaClient.spotifyMessage();
            cy = row(ui, x, cy, w, "Login state", loginState);
            if (!message.isBlank()) {
        cy = ui.paragraph(ui.fit(message, w - 8), x + 2, cy + 3, w - 4, Ui.DIM);
            } else {
        cy = ui.paragraph("Client ID is saved by LyricsZymu. The browser authorization returns to its existing callback listener.",
                        x + 2, cy + 3, w - 4, Ui.DIM);
            }
            return cy;
        }

        cy = ui.section("Spotify search", x, cy, w);
        StringBuilder query = ui.textField("music:spotify:query", x, cy,
                Math.max(45, w - 72), 25, "Search tracks and playlists…");
        if (ui.button("music:spotify:search", x + w - 66, cy, 66, 25, "Search", true)) {
            state.musicSpotifyVisibleCount = 7;
            dev.nebula.client.NebulaClient.searchSpotify(query.toString());
        }
        cy += 31;
        var catalog = dev.nebula.client.NebulaClient.spotifyCatalog();
        cy = row(ui, x, cy, w, "Status", catalog.loading() ? "Searching…" : catalog.status());
        // Match the YouTube catalog: show a compact first page and reveal more on demand.
        int shown = Math.min(catalog.items().size(), Math.max(7, state.musicSpotifyVisibleCount));
        for (int i = 0; i < shown; i++) {
            var item = catalog.items().get(i);
            boolean trackResult = item.type() == dev.nebula.client.music.model.CatalogItem.Type.TRACK;
            int actionW = Math.max(34, Math.min(48, w / (trackResult ? 6 : 5)));
            ui.card(x, cy, w, 40, 7, false);
            if (!dev.nebula.client.ui.render.Draw.culled(cy, 40)) {
                dev.nebula.client.music.CatalogArtworkTextureCache.render(
                        ui.g, item.artworkUri(), x + 5, cy + 4, 32);
            }
            int textW = Math.max(35, w - actionW * (trackResult ? 2 : 1) - 58);
            ui.text(ui.fit(item.title(), textW), x + 43, cy + 7, Ui.TEXT);
            ui.text(ui.fit(item.subtitle() + " · " + item.type().name().toLowerCase(java.util.Locale.ROOT),
                    textW), x + 43, cy + 22, Ui.DIM);
            if (trackResult && ui.button("music:spotify:queue:" + i,
                    x + w - actionW - 4, cy + 9, actionW, 22, "Queue", false)) {
                dev.nebula.client.NebulaClient.queueSpotifyResult(i);
            }
            int playX = x + w - actionW - 4 - (trackResult ? actionW + 3 : 0);
            if (ui.button("music:spotify:play:" + i, playX, cy + 9,
                    actionW, 22, trackResult ? "Play" : "Open", false)) {
                dev.nebula.client.NebulaClient.playSpotifyResult(i);
            }
            cy += 44;
        }
        if (catalog.items().isEmpty()) {
            cy = row(ui, x, cy, w, "Results", catalog.loading() ? "Loading Spotify catalog…" : "Search to load results");
        } else if (catalog.items().size() > shown) {
            if (ui.button("music:spotify:show-more", x, cy + 2, w, 23,
                    "Show more results (" + (catalog.items().size() - shown) + " remaining)", false)) {
                state.musicSpotifyVisibleCount = Math.min(catalog.items().size(), shown + 7);
            }
            cy += 27;
        }
        cy = ui.paragraph("Spotify playback is controlled through the existing SpotifyWeb session and active Spotify device; its queue is Spotify's remote queue.",
                x + 2, cy + 4, w - 4, Ui.DIM);
            return cy;
    }

    private static int player(Ui ui, UiState state, int x, int y, int w, boolean runtimeActive) {
        statusCard(ui, x, y, w, "MUSIC PLAYER", "One shared playback owner",
                runtimeActive ? "Controls use the existing LyricsZymu playback backend; no second player is created." : "Player controls stay unavailable until a source audio backend is installed.");
        int cy = y + 75;
        cy = ui.section("Player sections", x, cy, w);
        NowPlaying snapshot = dev.nebula.client.NebulaClient.musicSnapshot();
        String track = snapshot.hasTrack() ? snapshot.title + " · " + snapshot.artist : "No active track";
        cy = row(ui, x, cy, w, "Now playing", ui.fit(track, Math.max(45, w - 100)));
        if (snapshot.hasTrack()) {
            if (!snapshot.album.isBlank()) {
                cy = row(ui, x, cy, w, "Album", ui.fit(snapshot.album, Math.max(45, w / 2)));
            }
            if (!snapshot.sourceApp.isBlank()) {
                cy = row(ui, x, cy, w, "Source", snapshot.sourceApp);
            }
        }
        dev.nebula.client.music.ArtworkSnapshotStore.Snapshot artwork =
                dev.nebula.client.NebulaClient.musicArtwork();
        dev.nebula.client.music.MusicArtworkTextureCache.render(
                ui.g, artwork, x, cy, Math.min(58, w), 58);
        int artworkTextX = x + Math.min(66, w);
        String artworkStatus = artwork.isPresent()
                ? "Cover image loaded"
                : "Waiting for source artwork";
        ui.text("Cover artwork", artworkTextX, cy + 13, Ui.TEXT);
        ui.text(ui.fit(artworkStatus, Math.max(35, w - (artworkTextX - x) - 8)),
                artworkTextX, cy + 31, Ui.DIM);
        cy += 64;
        if (dev.nebula.client.NebulaClient.hasLyricsZymuBackend() && runtimeActive && snapshot.hasTrack()) {
            int controlGap = 3;
            int controlW = Math.max(25, (w - controlGap * 4) / 5);
            long currentPosition = snapshot.progressNow(0);
            if (ui.button("music:seek-back", x, cy, controlW, 24, "-10s", false)) {
                dev.nebula.client.NebulaClient.musicSeek(Math.max(0L, currentPosition - 10_000L));
            }
            if (ui.button("music:previous", x + controlW + controlGap, cy, controlW, 24, "Prev", false)) {
                dev.nebula.client.NebulaClient.musicPrevious();
            }
            if (ui.button("music:play-pause", x + (controlW + controlGap) * 2, cy, controlW, 24,
                    snapshot.playing ? "Pause" : "Play", true)) {
                dev.nebula.client.NebulaClient.musicPlayPause();
            }
            if (ui.button("music:next", x + (controlW + controlGap) * 3, cy, controlW, 24, "Next", false)) {
                dev.nebula.client.NebulaClient.musicNext();
            }
            if (ui.button("music:seek-forward", x + (controlW + controlGap) * 4, cy, controlW, 24, "+10s", false)) {
                long target = currentPosition + 10_000L;
                if (snapshot.durationMs > 0L) target = Math.min(snapshot.durationMs, target);
                dev.nebula.client.NebulaClient.musicSeek(target);
            }
            cy += 30;
            String progress = formatTime(currentPosition) + " / " + formatTime(snapshot.durationMs);
            cy = row(ui, x, cy, w, "Position", progress);
        }
        cy = ui.paragraph("The same playback session powers Local Music, Queue and Playlists in their own tabs.",
                x + 2, cy + 4, w - 4, Ui.DIM);
        return cy;
    }

    private static int localMusic(Ui ui, UiState state, int x, int y, int w) {
        int cy = y;
        cy = ui.section("Local Music", x, cy + 2, w);
        boolean localReady = dev.nebula.client.NebulaClient.hasLocalMusicCatalogBackend();
        StringBuilder localQuery = ui.textField("music:local:query", x, cy,
                Math.max(45, w - 72), 25, "Search files on this device…");
        if (ui.button("music:local:search", x + w - 66, cy, 66, 25, "Scan", true)) {
            state.musicLocalVisibleCount = 5;
            dev.nebula.client.NebulaClient.searchLocalMusic(localQuery.toString());
        }
        cy += 31;
        if (!localReady) {
            cy = row(ui, x, cy, w, "Device library", "LyricsZymu local scanner unavailable");
        } else {
            var localCatalog = dev.nebula.client.NebulaClient.localMusicCatalog();
            cy = row(ui, x, cy, w, "Scan status",
                    localCatalog.loading() ? "Scanning…" : localCatalog.status());
            // Keep the local catalog progressive on small screens; the show-more
            // action below must remain reachable in both portrait and landscape.
            int localShown = Math.min(localCatalog.items().size(),
                    Math.max(5, state.musicLocalVisibleCount));
            for (int i = 0; i < localShown; i++) {
                var item = localCatalog.items().get(i);
                int localActionW = Math.max(34, Math.min(46, w / 6));
                int localTextW = Math.max(35, w - localActionW * 2 - 24);
                ui.card(x, cy, w, 27, 7, false);
                ui.text(ui.fit(item.title(), localTextW), x + 7, cy + 4, Ui.TEXT);
                ui.text(ui.fit(item.subtitle(), localTextW), x + 7, cy + 16, Ui.DIM);
                if (ui.button("music:local:play:" + i, x + w - localActionW * 2 - 5, cy + 3,
                        localActionW, 21, "Play", false)) {
                    dev.nebula.client.NebulaClient.playLocalMusicResult(i);
                }
                if (ui.button("music:local:queue:" + i, x + w - localActionW - 2, cy + 3,
                        localActionW, 21, "Queue", false)) {
                    dev.nebula.client.NebulaClient.queueLocalMusicResult(i);
                }
                cy += 31;
            }
            if (localCatalog.items().isEmpty()) {
                cy = row(ui, x, cy, w, "Device library",
                        localCatalog.loading() ? "Looking for audio files…" : "No local audio found");
            } else if (localCatalog.items().size() > localShown) {
                if (ui.button("music:local:show-more", x, cy + 2, w, 22, "Show more local tracks", false)) {
                    state.musicLocalVisibleCount = Math.min(localCatalog.items().size(), localShown + 5);
                }
                cy += 26;
            }
        }
        return cy;
    }

    private static int queue(Ui ui, UiState state, int x, int y, int w) {
        int cy = y;
        var collections = dev.nebula.client.NebulaClient.musicCollections();
        var queue = collections.queue();
        cy = row(ui, x, cy, w, "Queue", queue.tracks().size() + " tracks · repeat "
                + queue.repeatMode() + " · shuffle " + (queue.shuffle() ? "on" : "off"));
        int actionGap = 4;
        int actionW = Math.max(28, (w - actionGap * 3) / 4);
        if (ui.button("music:queue:repeat", x, cy, actionW, 22, "Repeat", false)) {
            dev.nebula.client.NebulaClient.musicQueueCycleRepeat();
        }
        if (ui.button("music:queue:shuffle", x + actionW + actionGap, cy, actionW, 22, "Shuffle", queue.shuffle())) {
            dev.nebula.client.NebulaClient.musicQueueToggleShuffle();
        }
        if (ui.button("music:queue:add-current", x + (actionW + actionGap) * 2, cy, actionW, 22, "Save", false)) {
            dev.nebula.client.NebulaClient.musicPlaylistAddCurrent(collections.selectedPlaylistId());
        }
        if (ui.button("music:queue:clear", x + (actionW + actionGap) * 3, cy, actionW, 22, "Clear", false)) {
            dev.nebula.client.NebulaClient.musicQueueClear();
        }
        cy += 27;
        if (!queue.tracks().isEmpty()) {
            cy = ui.section("Current queue", x, cy + 2, w);
            int shown = Math.min(Math.max(6, state.musicQueueVisibleCount), queue.tracks().size());
            int rowActionW = Math.max(28, Math.min(42, (w - 90) / 2));
            for (int i = 0; i < shown; i++) {
                var item = queue.tracks().get(i);
                String marker = i == queue.currentIndex() ? "▶ " : "  ";
                ui.card(x, cy, w, 25, 7, false);
                ui.text(ui.fit(marker + item.title(), Math.max(35, w - rowActionW * 2 - 24)),
                        x + 7, cy + 7, Ui.TEXT);
                if (ui.button("music:queue:play:" + i, x + w - rowActionW * 2 - 4, cy + 2,
                        rowActionW, 21, "Play", i == queue.currentIndex())) {
                    dev.nebula.client.NebulaClient.musicQueuePlay(i);
                }
                if (ui.button("music:queue:remove:" + i, x + w - rowActionW - 2, cy + 2,
                        rowActionW, 21, "Remove", false)) {
                    dev.nebula.client.NebulaClient.musicQueueRemove(i);
                }
                cy += 29;
            }
            if (queue.tracks().size() > shown) {
                if (ui.button("music:queue:show-more", x, cy + 2, w, 22, "Show more queue tracks", false)) {
                    state.musicQueueVisibleCount = Math.min(queue.tracks().size(), shown + 6);
                }
                cy += 26;
            }
        }
        return cy;
    }

    private static int playlists(Ui ui, UiState state, int x, int y, int w) {
        int cy = y;
        var collections = dev.nebula.client.NebulaClient.musicCollections();
        cy = ui.section("Playlists", x, cy + 2, w);
        int playlistActionW = Math.max(30, Math.min(48, (w - 12) / 3));
        if (ui.button("music:playlist:create", x, cy, playlistActionW, 22, "New", false)) {
            dev.nebula.client.NebulaClient.musicPlaylistCreate("Nebula Playlist");
        }
        if (ui.button("music:playlist:save-current", x + playlistActionW + 4, cy, playlistActionW, 22,
                "Add current", false)) {
            dev.nebula.client.NebulaClient.musicPlaylistAddCurrent(collections.selectedPlaylistId());
        }
        if (ui.button("music:playlist:delete-selected", x + (playlistActionW + 4) * 2, cy, playlistActionW, 22,
                "Delete", false)) {
            dev.nebula.client.NebulaClient.musicPlaylistDelete(collections.selectedPlaylistId());
        }
        cy += 27;
        if (collections.playlists().isEmpty()) {
            cy = row(ui, x, cy, w, "Library", "No saved playlists yet");
        } else {
            int shown = Math.min(Math.max(5, state.musicPlaylistVisibleCount), collections.playlists().size());
            for (int i = 0; i < shown; i++) {
                var playlist = collections.playlists().get(i);
                boolean selected = playlist.id().equals(collections.selectedPlaylistId());
                int nameW = Math.max(35, w - playlistActionW * 2 - 18);
                ui.card(x, cy, w, 25, 7, selected);
                ui.text(ui.fit(playlist.name() + (selected ? " •" : ""), nameW),
                        x + 7, cy + 7, Ui.TEXT);
                if (ui.button("music:playlist:select:" + i, x + w - playlistActionW * 2 - 4,
                        cy + 2, playlistActionW, 21, "Select", selected)) {
                    state.musicPlaylistTrackVisibleCount = 6;
                    dev.nebula.client.NebulaClient.musicPlaylistSelect(playlist.id());
                }
                if (ui.button("music:playlist:play:" + i, x + w - playlistActionW - 2,
                        cy + 2, playlistActionW, 21, "Play", false)) {
                    dev.nebula.client.NebulaClient.musicPlaylistPlay(playlist.id());
                }
                cy += 29;
            }
            if (collections.playlists().size() > shown) {
                if (ui.button("music:playlist:show-more", x, cy + 2, w, 22, "Show more playlists", false)) {
                    state.musicPlaylistVisibleCount = Math.min(collections.playlists().size(), shown + 5);
                }
                cy += 26;
            }
        }

        var selectedPlaylist = collections.playlists().stream()
                .filter(playlist -> playlist.id().equals(collections.selectedPlaylistId()))
                .findFirst().orElse(null);
        if (selectedPlaylist != null) {
            cy = ui.section("Tracks · " + selectedPlaylist.name(), x, cy + 2, w);
            if (selectedPlaylist.tracks().isEmpty()) {
                cy = row(ui, x, cy, w, "Playlist", "No tracks saved yet");
            } else {
                int trackShown = Math.min(Math.max(6, state.musicPlaylistTrackVisibleCount), selectedPlaylist.tracks().size());
                int removeW = Math.max(38, Math.min(48, w / 5));
                for (int i = 0; i < trackShown; i++) {
                    var playlistTrack = selectedPlaylist.tracks().get(i);
                    ui.card(x, cy, w, 27, 7, false);
                    ui.text(ui.fit(playlistTrack.title(), Math.max(35, w - removeW - 22)),
                            x + 7, cy + 4, Ui.TEXT);
                    ui.text(ui.fit(playlistTrack.subtitle(), Math.max(35, w - removeW - 22)),
                            x + 7, cy + 16, Ui.DIM);
                    if (ui.button("music:playlist:remove:" + i, x + w - removeW - 4,
                            cy + 3, removeW, 21, "Remove", false)) {
                        dev.nebula.client.NebulaClient.musicPlaylistRemoveTrack(selectedPlaylist.id(), i);
                    }
                    cy += 31;
                }
                if (selectedPlaylist.tracks().size() > trackShown) {
                    if (ui.button("music:playlist:tracks:show-more", x, cy + 2, w, 22,
                            "Show more playlist tracks", false)) {
                        state.musicPlaylistTrackVisibleCount = Math.min(
                                selectedPlaylist.tracks().size(), trackShown + 6);
                    }
                    cy += 26;
                }
            }
        }
        cy = ui.paragraph("Playlists remain backed by the single shared collection manager.",
                x + 2, cy + 4, w - 4, Ui.DIM);
        return cy;
    }

    private static int hueFromRgb(int color) {
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), delta = max - min;
        if (delta == 0f) return 270;
        float hue = max == r ? 60f * (((g - b) / delta) % 6f)
                : max == g ? 60f * ((b - r) / delta + 2f) : 60f * ((r - g) / delta + 4f);
        return Math.floorMod(Math.round(hue), 360);
    }

    private static int hueColor(int hue, float saturation, float value) {
        float h = Math.floorMod(hue, 360) / 60f;
        float c = value * saturation, x = c * (1f - Math.abs(h % 2f - 1f)), m = value - c;
        float r = 0f, g = 0f, b = 0f;
        if (h < 1f) { r = c; g = x; } else if (h < 2f) { r = x; g = c; }
        else if (h < 3f) { g = c; b = x; } else if (h < 4f) { g = x; b = c; }
        else if (h < 5f) { r = x; b = c; } else { r = c; b = x; }
        return 0xFF000000 | (Math.round((r + m) * 255f) << 16)
                | (Math.round((g + m) * 255f) << 8) | Math.round((b + m) * 255f);
    }

    private static String formatTime(long milliseconds) {
        long seconds = Math.max(0L, milliseconds) / 1000L;
        return (seconds / 60L) + ":" + String.format(java.util.Locale.ROOT, "%02d", seconds % 60L);
    }

    private static void statusCard(Ui ui, int x, int y, int w,
                                   String eyebrow, String title, String detail) {
        ui.card(x, y, w, 66, 9, false);
        ui.text(eyebrow, x + 9, y + 7, Ui.DIM);
        ui.text(title, x + 9, y + 21, Ui.TEXT);
        ui.text(ui.fit(detail, w - 18), x + 9, y + 42, Ui.DIM);
    }

    private static int row(Ui ui, int x, int y, int w, String label, String value) {
        ui.card(x, y, w, 23, 7, false);
        ui.text(label, x + 8, y + 7, Ui.TEXT);
        ui.textRight(ui.fit(value, Math.max(45, w / 2)), x + w - 8, y + 7, Ui.DIM);
        return y + 27;
    }
}
