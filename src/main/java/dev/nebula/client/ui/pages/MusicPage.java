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
            "Lyrics", "YouTube Music", "Spotify", "Music Player", "Local Music", "Queue", "Playlist"
    };

    private MusicPage() {
    }

    public static void render(Ui ui, UiState state, int x, int y, int w, int h) {
        String scrollId = "scroll:music:" + state.musicHubTab;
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
            case 1 -> youtube(ui, state, x, cy, w, runtimeActive);
            case 2 -> spotify(ui, state, x, cy, w, runtimeConfigured);
            case 3 -> player(ui, state, x, cy, w, runtimeActive);
            case 4 -> localMusic(ui, state, x, cy, w);
            case 5 -> queue(ui, state, x, cy, w);
            case 6 -> playlists(ui, state, x, cy, w);
            default -> throw new IllegalStateException("Unknown music tab");
        };
    }

    private static String compactLabel(String label) {
        return switch (label) {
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
        cy = ui.section("Lyrics style", x, cy + 5, w);
        var styles = dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.values();
        var selectedStyle = dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.fromSourceName(ui.cfg.lyricsStyle);
        int styleIndex = selectedStyle.ordinal();
        int half = Math.max(28, (w - 6) / 2);
        if (ui.button("music:lyrics:style:previous", x, cy, half, 23, "‹ Style", false)) {
            ui.cfg.lyricsStyle = styles[Math.floorMod(styleIndex - 1, styles.length)].name();
            dev.nebula.client.config.NebulaConfig.save();
        }
        if (ui.button("music:lyrics:style:next", x + half + 6, cy, half, 23, "Style ›", true)) {
            ui.cfg.lyricsStyle = styles[(styleIndex + 1) % styles.length].name();
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 25;
        ui.text("Selected: " + selectedStyle.sourceName(), x + 3, cy + 2, ui.accent());
        cy += 17;

        cy = ui.section("Position & appearance", x, cy + 3, w);
        var positions = dev.nebula.client.music.lyrics.LyricsStyleSettings.Position.values();
        var selectedPosition = dev.nebula.client.music.lyrics.LyricsStyleSettings.Position.fromName(ui.cfg.lyricsPosition);
        int positionIndex = selectedPosition.ordinal();
        if (ui.button("music:lyrics:position:previous", x, cy, half, 23, "‹ Position", false)) {
            ui.cfg.lyricsPosition = positions[Math.floorMod(positionIndex - 1, positions.length)].name();
            dev.nebula.client.config.NebulaConfig.save();
        }
        if (ui.button("music:lyrics:position:next", x + half + 6, cy, half, 23, "Position ›", false)) {
            ui.cfg.lyricsPosition = positions[(positionIndex + 1) % positions.length].name();
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 25;
        ui.text("Anchor: " + selectedPosition.name().replace('_', ' '), x + 3, cy + 2, Ui.DIM);
        cy += 17;

        cy = sliderRow(ui, x, cy, w, "Scale", "music:lyrics:scale", ui.cfg.lyricsScale, 50, 250,
                value -> ui.cfg.lyricsScale = value);
        cy = sliderRow(ui, x, cy, w, "Opacity", "music:lyrics:opacity", ui.cfg.lyricsOpacity, 0, 100,
                value -> ui.cfg.lyricsOpacity = value);
        cy = sliderRow(ui, x, cy, w, "Glow", "music:lyrics:glow", ui.cfg.lyricsGlow, 0, 100,
                value -> ui.cfg.lyricsGlow = value);
        cy = toggleRow(ui, x, cy, w, "Animated transitions", "music:lyrics:animated", ui.cfg.lyricsAnimated,
                value -> ui.cfg.lyricsAnimated = value);
        cy = toggleRow(ui, x, cy, w, "Extra visual effects", "music:lyrics:effects", ui.cfg.lyricsExtraEffects,
                value -> ui.cfg.lyricsExtraEffects = value);

        cy = ui.section("Lyrics colors & theme", x, cy + 4, w);
        var themeIds = Dev.lyricszymu.render.Themes.ALL.stream()
                .map(Dev.lyricszymu.render.Themes.Theme::id).toList();
        int themeIndex = Math.max(0, themeIds.indexOf(lyricConfig.theme));
        int themeButtonWidth = Math.max(34, Math.min(48, (w - 8) / 3));
        int themeButtonX = x + w - themeButtonWidth * 2 - 6;
        ui.text("Palette: " + lyricConfig.theme.replace('_', ' '), x + 3, cy + 7, Ui.TEXT);
        if (ui.button("music:lyrics:theme:previous", themeButtonX, cy + 5, themeButtonWidth, 22, "‹", false)) {
            lyricConfig.theme = themeIds.get(Math.floorMod(themeIndex - 1, themeIds.size()));
            lyricConfig.customTheme = false;
            dev.nebula.client.config.NebulaConfig.save();
        }
        if (ui.button("music:lyrics:theme:next", themeButtonX + themeButtonWidth + 6, cy + 5, themeButtonWidth, 22, "›", false)) {
            lyricConfig.theme = themeIds.get((themeIndex + 1) % themeIds.size());
            lyricConfig.customTheme = false;
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 34;
        cy = toggleRow(ui, x, cy, w, "Use custom lyric colors", "music:lyrics:custom-theme",
                lyricConfig.customTheme, value -> lyricConfig.customTheme = value);
        cy = toggleRow(ui, x, cy, w, "Single-color palette override", "music:lyrics:single-color",
                lyricConfig.singleColor != 0, value -> {
                    lyricConfig.singleColor = value ? Dev.lyricszymu.render.Themes.SINGLE[0] : 0;
                });
        if (lyricConfig.customTheme) {
            int[] customColors = Dev.lyricszymu.render.Themes.SINGLE;
            int colorButtonWidth = Math.max(34, Math.min(48, (w - 8) / 3));
            int colorButtonX = x + w - colorButtonWidth * 2 - 6;
            int mainIndex = colorIndex(customColors, lyricConfig.customMain);
            int accentIndex = colorIndex(customColors, lyricConfig.customA);
            int glowIndex = colorIndex(customColors, lyricConfig.customB);
            ui.text("Custom main  #" + String.format(java.util.Locale.ROOT, "%06X", lyricConfig.customMain & 0xFFFFFF),
                    x + 3, cy + 7, Ui.TEXT);
            if (ui.button("music:lyrics:custom-main:previous", colorButtonX, cy + 5, colorButtonWidth, 22, "‹", false)) {
                lyricConfig.customMain = customColors[Math.floorMod(mainIndex - 1, customColors.length)];
                dev.nebula.client.config.NebulaConfig.save();
            }
            if (ui.button("music:lyrics:custom-main:next", colorButtonX + colorButtonWidth + 6, cy + 5,
                    colorButtonWidth, 22, "›", false)) {
                lyricConfig.customMain = customColors[(mainIndex + 1) % customColors.length];
                dev.nebula.client.config.NebulaConfig.save();
            }
            cy += 31;
            ui.text("Custom accent  #" + String.format(java.util.Locale.ROOT, "%06X", lyricConfig.customA & 0xFFFFFF),
                    x + 3, cy + 7, Ui.TEXT);
            if (ui.button("music:lyrics:custom-accent:previous", colorButtonX, cy + 5, colorButtonWidth, 22, "‹", false)) {
                lyricConfig.customA = customColors[Math.floorMod(accentIndex - 1, customColors.length)];
                dev.nebula.client.config.NebulaConfig.save();
            }
            if (ui.button("music:lyrics:custom-accent:next", colorButtonX + colorButtonWidth + 6, cy + 5,
                    colorButtonWidth, 22, "›", false)) {
                lyricConfig.customA = customColors[(accentIndex + 1) % customColors.length];
                dev.nebula.client.config.NebulaConfig.save();
            }
            cy += 31;
            ui.text("Custom glow  #" + String.format(java.util.Locale.ROOT, "%06X", lyricConfig.customB & 0xFFFFFF),
                    x + 3, cy + 7, Ui.TEXT);
            if (ui.button("music:lyrics:custom-glow:previous", colorButtonX, cy + 5, colorButtonWidth, 22, "‹", false)) {
                lyricConfig.customB = customColors[Math.floorMod(glowIndex - 1, customColors.length)];
                dev.nebula.client.config.NebulaConfig.save();
            }
            if (ui.button("music:lyrics:custom-glow:next", colorButtonX + colorButtonWidth + 6, cy + 5,
                    colorButtonWidth, 22, "›", false)) {
                lyricConfig.customB = customColors[(glowIndex + 1) % customColors.length];
                dev.nebula.client.config.NebulaConfig.save();
            }
            cy += 31;
        }

        cy = ui.section("Lyrics font", x, cy + 4, w);
        var lyricFonts = dev.nebula.client.font.NebulaFont.values();
        var selectedFont = dev.nebula.client.font.NebulaFont.byId(lyricConfig.font);
        int fontIndex = selectedFont.ordinal();
        int fontButtonWidth = Math.max(34, Math.min(48, (w - 8) / 3));
        int fontButtonX = x + w - fontButtonWidth * 2 - 6;
        ui.text(selectedFont.display, x + 3, cy + 7, Ui.TEXT);
        ui.text(selectedFont.category.label, x + 3, cy + 20, Ui.DIM);
        if (ui.button("music:lyrics:font:previous", fontButtonX, cy + 5, fontButtonWidth, 22, "‹", false)) {
            lyricConfig.font = lyricFonts[Math.floorMod(fontIndex - 1, lyricFonts.length)].id;
            dev.nebula.client.config.NebulaConfig.save();
        }
        if (ui.button("music:lyrics:font:next", fontButtonX + fontButtonWidth + 6, cy + 5,
                fontButtonWidth, 22, "›", false)) {
            lyricConfig.font = lyricFonts[(fontIndex + 1) % lyricFonts.length].id;
            dev.nebula.client.config.NebulaConfig.save();
        }
        cy += 34;

        cy = ui.section("Text behavior", x, cy + 4, w);
        cy = toggleRow(ui, x, cy, w, "All caps", "music:lyrics:all-caps", lyricConfig.allCaps,
                value -> lyricConfig.allCaps = value);
        cy = toggleRow(ui, x, cy, w, "Vary word sizes", "music:lyrics:vary-sizes", lyricConfig.varySizes,
                value -> lyricConfig.varySizes = value);
        cy = toggleRow(ui, x, cy, w, "Arc layout", "music:lyrics:arc-layout", lyricConfig.arcLayout,
                value -> lyricConfig.arcLayout = value);
        cy = toggleRow(ui, x, cy, w, "Neon glow", "music:lyrics:neon-glow", lyricConfig.glow,
                value -> lyricConfig.glow = value);
        cy = toggleRow(ui, x, cy, w, "Beat-reactive glow", "music:lyrics:beat-glow", lyricConfig.beatGlow,
                value -> lyricConfig.beatGlow = value);
        cy = toggleRow(ui, x, cy, w, "Text shadow", "music:lyrics:text-shadow", lyricConfig.textShadow > 0,
                value -> lyricConfig.textShadow = value ? 1 : 0);
        cy = sliderRow(ui, x, cy, w, "Visible lines", "music:lyrics:max-lines", lyricConfig.maxLines, 1, 8,
                value -> lyricConfig.maxLines = value);
        cy = sliderRow(ui, x, cy, w, "Lyric offset (ms)", "music:lyrics:offset", lyricConfig.lyricOffsetMs, -5000, 5000,
                value -> lyricConfig.lyricOffsetMs = value);

        cy = ui.section("Style-specific settings", x, cy + 4, w);
        if (selectedStyle == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.KINETIC) {
            cy = enumRow(ui, x, cy, w, "Kinetic dimension", "music:lyrics:kinetic-dimension",
                    lyricConfig.kineticDimension, Dev.lyricszymu.config.LZConfig.KineticDimension.values(),
                    value -> lyricConfig.kineticDimension = value);
            cy = enumRow(ui, x, cy, w, "Kinetic colors", "music:lyrics:kinetic-color",
                    lyricConfig.kineticColorMode, Dev.lyricszymu.config.LZConfig.KineticColorMode.values(),
                    value -> lyricConfig.kineticColorMode = value);
            cy = enumRow(ui, x, cy, w, "Kinetic neon", "music:lyrics:kinetic-neon",
                    lyricConfig.kineticNeonColor, Dev.lyricszymu.config.LZConfig.WorldLyricNeonColor.values(),
                    value -> lyricConfig.kineticNeonColor = value);
        }
        if (selectedStyle == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.WORLD_3D) {
            cy = enumRow(ui, x, cy, w, "World 3D layout", "music:lyrics:world-layout",
                    lyricConfig.world3dLayout, Dev.lyricszymu.config.LZConfig.WorldLyricLayout.values(),
                    value -> lyricConfig.world3dLayout = value);
            cy = enumRow(ui, x, cy, w, "World 3D colors", "music:lyrics:world-color",
                    lyricConfig.world3dColorMode, Dev.lyricszymu.config.LZConfig.WorldLyricColorMode.values(),
                    value -> lyricConfig.world3dColorMode = value);
            cy = enumRow(ui, x, cy, w, "World 3D neon", "music:lyrics:world-neon",
                    lyricConfig.world3dNeonColor, Dev.lyricszymu.config.LZConfig.WorldLyricNeonColor.values(),
                    value -> lyricConfig.world3dNeonColor = value);
            cy = enumRow(ui, x, cy, w, "World 3D exit", "music:lyrics:world-exit",
                    lyricConfig.world3dExitMode, Dev.lyricszymu.config.LZConfig.WorldLyricExitMode.values(),
                    value -> lyricConfig.world3dExitMode = value);
            cy = toggleRow(ui, x, cy, w, "Follow camera", "music:lyrics:world-follow-camera",
                    lyricConfig.world3dFollowCamera, value -> lyricConfig.world3dFollowCamera = value);
            cy = toggleRow(ui, x, cy, w, "Show through blocks", "music:lyrics:world-underground",
                    lyricConfig.showUnderground, value -> lyricConfig.showUnderground = value);
            cy = toggleRow(ui, x, cy, w, "Random world placement", "music:lyrics:world-random",
                    lyricConfig.randomPosition, value -> lyricConfig.randomPosition = value);
            cy = toggleRow(ui, x, cy, w, "Lock world placement", "music:lyrics:world-lock",
                    lyricConfig.viewLock, value -> lyricConfig.viewLock = value);
            cy = toggleRow(ui, x, cy, w, "Follow player view", "music:lyrics:world-follow-view",
                    lyricConfig.followView, value -> lyricConfig.followView = value);
            cy = sliderRow(ui, x, cy, w, "World height (x100)", "music:lyrics:world-height",
                    Math.round(lyricConfig.floatHeight * 100), -100, 300,
                    value -> lyricConfig.floatHeight = value / 100.0F);
            cy = sliderRow(ui, x, cy, w, "World distance (%)", "music:lyrics:world-distance",
                    Math.round(lyricConfig.lyricsDistance * 100), 75, 135,
                    value -> lyricConfig.lyricsDistance = value / 100.0F);
        }
        if (selectedStyle == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.SKY) {
            cy = toggleRow(ui, x, cy, w, "Sky follows camera", "music:lyrics:sky-follow",
                    lyricConfig.skyFollow, value -> lyricConfig.skyFollow = value);
            cy = toggleRow(ui, x, cy, w, "Sky word particles", "music:lyrics:sky-words",
                    lyricConfig.skyWords, value -> lyricConfig.skyWords = value);
            cy = sliderRow(ui, x, cy, w, "Sky distance", "music:lyrics:sky-distance",
                    Math.round(lyricConfig.skyDistance), 25, 300,
                    value -> lyricConfig.skyDistance = value);
        }
        if (selectedStyle == dev.nebula.client.music.lyrics.LyricsStyleSettings.Style.FLOATING) {
            cy = toggleRow(ui, x, cy, w, "Random floating position", "music:lyrics:floating-random",
                    lyricConfig.randomPosition, value -> lyricConfig.randomPosition = value);
            cy = toggleRow(ui, x, cy, w, "Music note particles", "music:lyrics:floating-notes",
                    lyricConfig.musicNotes, value -> lyricConfig.musicNotes = value);
            cy = sliderRow(ui, x, cy, w, "Floating height (x100)", "music:lyrics:floating-height",
                    Math.round(lyricConfig.floatHeight * 100), -100, 300,
                    value -> lyricConfig.floatHeight = value / 100.0F);
        }
        cy = enumRow(ui, x, cy, w, "Text style", "music:lyrics:text-style",
                lyricConfig.textStyle, Dev.lyricszymu.config.LZConfig.TextStyle.values(),
                value -> lyricConfig.textStyle = value);
        cy = enumRow(ui, x, cy, w, "Enter animation", "music:lyrics:enter-animation",
                lyricConfig.enterAnim, Dev.lyricszymu.config.LZConfig.EnterAnim.values(),
                value -> lyricConfig.enterAnim = value);
        cy = enumRow(ui, x, cy, w, "Exit animation", "music:lyrics:exit-animation",
                lyricConfig.exitAnim, Dev.lyricszymu.config.LZConfig.ExitAnim.values(),
                value -> lyricConfig.exitAnim = value);
        cy = sliderRow(ui, x, cy, w, "Animation speed (x100)", "music:lyrics:animation-speed",
                Math.round(lyricConfig.animSpeed * 100), 30, 300,
                value -> lyricConfig.animSpeed = value / 100.0F);
        cy = sliderRow(ui, x, cy, w, "Text opacity", "music:lyrics:text-opacity",
                Math.round(lyricConfig.textOpacity * 100), 0, 100,
                value -> lyricConfig.textOpacity = value / 100.0F);
        cy = toggleRow(ui, x, cy, w, "Two-color gradient", "music:lyrics:two-color",
                lyricConfig.twoColor, value -> lyricConfig.twoColor = value);
        cy = sliderRow(ui, x, cy, w, "Gradient strength", "music:lyrics:two-color-strength",
                Math.round(lyricConfig.twoColorStrength * 100), 0, 100,
                value -> lyricConfig.twoColorStrength = value / 100.0F);
        cy = ui.paragraph("Lyrics presentation and source settings are saved in the shared Nebula configuration.",
                x + 2, cy + 4, w - 4, Ui.DIM);
        return cy;
    }

    private static <E extends Enum<E>> int enumRow(Ui ui, int x, int y, int w,
                                                         String label, String id, E value,
                                                         E[] values, java.util.function.Consumer<E> setter) {
        int buttonWidth = Math.max(34, Math.min(48, (w - 8) / 3));
        int left = x + w - buttonWidth * 2 - 6;
        ui.text(label, x + 3, y + 7, Ui.TEXT);
        ui.text(ui.fit(value.name().replace('_', ' '), Math.max(35, left - x - 8)),
                x + 3, y + 20, Ui.DIM);
        int index = value.ordinal();
        if (ui.button(id + ":previous", left, y + 5, buttonWidth, 22, "‹", false)) {
            setter.accept(values[Math.floorMod(index - 1, values.length)]);
            dev.nebula.client.config.NebulaConfig.save();
        }
        if (ui.button(id + ":next", left + buttonWidth + 6, y + 5, buttonWidth, 22, "›", false)) {
            setter.accept(values[(index + 1) % values.length]);
            dev.nebula.client.config.NebulaConfig.save();
        }
        return y + 34;
    }

    private static int sliderRow(Ui ui, int x, int y, int w, String label, String id,
                                 int value, int min, int max, java.util.function.IntConsumer setter) {
        ui.text(label + ": " + value, x + 3, y + 2, Ui.TEXT);
        int next = ui.slider(id, x + 3, y + 17, Math.max(30, w - 10), value, min, max);
        if (next != value) {
            setter.accept(next);
            dev.nebula.client.config.NebulaConfig.save();
        }
        return y + 34;
    }

    private static int toggleRow(Ui ui, int x, int y, int w, String label, String id,
                                 boolean value, java.util.function.Consumer<Boolean> setter) {
        ui.text(label, x + 3, y + 3, Ui.TEXT);
        boolean next = ui.toggle(id, x + w - 29, y + 4, value);
        if (next != value) {
            setter.accept(next);
            dev.nebula.client.config.NebulaConfig.save();
        }
        return y + 22;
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
            int actionW = Math.max(34, Math.min(44, w / 8));
            int textW = Math.max(35, w - actionW * 3 - 60);
            for (int i = 0; i < shown; i++) {
                var item = catalog.items().get(i);
                ui.card(x, cy, w, 40, 7, false);
                if (!dev.nebula.client.ui.render.Draw.culled(cy, 40)) {
                    dev.nebula.client.music.CatalogArtworkTextureCache.render(
                            ui.g, item.artworkUri(), x + 5, cy + 4, 32);
                }
                ui.text(ui.fit(item.title(), textW), x + 43, cy + 7, Ui.TEXT);
                ui.text(ui.fit(item.subtitle(), textW), x + 43, cy + 22, Ui.DIM);
                int actionX = x + w - actionW * 3 - 7;
                if (ui.button("music:yt:play:" + i, actionX, cy + 9,
                        actionW, 22, "Play", false)) {
                    dev.nebula.client.NebulaClient.playYouTubeMusicResult(i);
                }
                if (ui.button("music:yt:queue:" + i, actionX + actionW + 2, cy + 9,
                        actionW, 22, "Queue", false)) {
                    dev.nebula.client.NebulaClient.queueYouTubeMusicResult(i);
                }
                boolean downloaded = dev.nebula.client.NebulaClient.isYouTubeMusicResultDownloaded(i);
                boolean downloading = dev.nebula.client.NebulaClient.isYouTubeMusicResultDownloading(i);
                String downloadLabel = downloaded ? "Saved" : downloading
                        ? dev.nebula.client.NebulaClient.youtubeMusicDownloadProgress(i) + "%" : "Save";
                if (ui.button("music:yt:download:" + i, actionX + (actionW + 2) * 2, cy + 9,
                        actionW, 22, downloadLabel, downloaded || downloading)) {
                    dev.nebula.client.NebulaClient.downloadYouTubeMusicResult(i);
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
            int actionCount = trackResult ? 3 : 1;
            int actionW = Math.max(30, Math.min(42, w / (trackResult ? 8 : 5)));
            ui.card(x, cy, w, 40, 7, false);
            if (!dev.nebula.client.ui.render.Draw.culled(cy, 40)) {
                dev.nebula.client.music.CatalogArtworkTextureCache.render(
                        ui.g, item.artworkUri(), x + 5, cy + 4, 32);
            }
            int textW = Math.max(35, w - actionW * actionCount - 58);
            ui.text(ui.fit(item.title(), textW), x + 43, cy + 7, Ui.TEXT);
            ui.text(ui.fit(item.subtitle() + " · " + item.type().name().toLowerCase(java.util.Locale.ROOT),
                    textW), x + 43, cy + 22, Ui.DIM);
            int rightX = x + w - actionW - 4;
            if (trackResult && ui.button("music:spotify:queue:" + i,
                    rightX, cy + 9, actionW, 22, "Queue", false)) {
                dev.nebula.client.NebulaClient.queueSpotifyResult(i);
            }
            int playX = rightX - (trackResult ? actionW + 3 : 0);
            if (ui.button("music:spotify:play:" + i, playX, cy + 9,
                    actionW, 22, trackResult ? "Play" : "Open", false)) {
                dev.nebula.client.NebulaClient.playSpotifyResult(i);
            }
            if (trackResult) {
                int saveX = playX - actionW - 3;
                boolean downloaded = dev.nebula.client.NebulaClient.isSpotifyResultDownloaded(i);
                boolean downloading = dev.nebula.client.NebulaClient.isSpotifyResultDownloading(i);
                String downloadLabel = downloaded ? "Saved" : downloading
                        ? dev.nebula.client.NebulaClient.spotifyDownloadProgress(i) + "%" : "Save";
                if (ui.button("music:spotify:download:" + i, saveX, cy + 9,
                        actionW, 22, downloadLabel, downloaded || downloading)) {
                    dev.nebula.client.NebulaClient.downloadSpotifyResult(i);
                }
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

    private static int colorIndex(int[] colors, int selected) {
        for (int i = 0; i < colors.length; i++) {
            if (colors[i] == selected) return i;
        }
        return 0;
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
