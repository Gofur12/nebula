package dev.nebula.client.ui;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.journey.JourneyShader;
import dev.nebula.client.ui.layout.Layout;
import dev.nebula.client.ui.menu.SelectMenu;
import dev.nebula.client.ui.menu.TitleEffects;
import dev.nebula.client.ui.menu.BackgroundPickerScreen;
import dev.nebula.client.ui.menu.MenuBackgrounds;
import dev.nebula.client.ui.menu.MiniOptions;
import dev.nebula.client.ui.menu.HoloShader;
import dev.nebula.client.ui.menu.TitleAudio;
import dev.nebula.client.ui.pages.Pages;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.SpaceRenderer;
import dev.nebula.client.ui.render.SpaceScene;
import dev.nebula.client.ui.render.MenuBackdrop;
import dev.nebula.client.ui.render.Logo;
import com.nebula.client.visual.AnimatedPanorama;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Nebula-styled replacement for Minecraft's title screen. Every button opens the real Minecraft
 * screen (world list, server list, options), which the menu skin then restyles.
 */
public final class NebulaTitleScreen extends Screen {
    private static final int W = 620, H = 320;
    private final Ui ui = new Ui();
    private long lastNanos = System.nanoTime();
    private float scale = 1f;
    private int ox, oy;
    private float pw, ph;
    private float previewYaw = -20f;
    private boolean previewDragging;
    private long openedAt = System.currentTimeMillis();
    private final TitleEffects effects = new TitleEffects();
    private final long[] crystalTaken = new long[3];
    private int crystals;
    private long cheerStart = -1;
    private double dragDistance;
    private boolean leftForMenu, returning, leftForOptions;
    private long unzoomAt;
    private static final float ZOOM_MS = 620f;
    private static final float MOVE_MS = 950f;
    private long warpStart;
    private int warpAction = -1;
    private int lastMouseX, lastMouseY;
    private boolean shaderBackground; // latar digambar shader, jadi astronot boleh di bawah GUI
    private boolean lastPanoramaEnabled;
    private int lastPanoramaFps = -1, lastPanoramaPan = -1, lastPanoramaZoom = -1;

    public NebulaTitleScreen() {
        super(Component.literal("Nebula Client"));
    }

    @Override public boolean shouldCloseOnEsc() { return false; }

    @Override public void added() {
        super.added();
        openedAt = System.currentTimeMillis();
        warpAction = -1;
        previewDragging = false;
        returning = leftForMenu;
        leftForMenu = false;
        if (returning) JourneyShader.suit(false); // lepas helm dan jetpack sambil kembali
        // kembali dari Options: layar mengecil lagi ke monitor
        unzoomAt = leftForOptions ? openedAt : 0L;
        if (leftForOptions) TitleAudio.play("holo_close", 1f);
        leftForOptions = false;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // drawn in render()
    }

    private double lx(double sx) { return (sx - (ox + pw / 2.0)) / scale + W / 2.0; }

    private double ly(double sy) { return (sy - (oy + ph / 2.0)) / scale + H / 2.0; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        long nn = System.nanoTime();
        float dt = (nn - lastNanos) / 1_000_000_000f;
        lastNanos = nn;
        NebulaConfig cfg = NebulaConfig.get();

        boolean panoramaEnabled = cfg.moduleStates.getOrDefault("animated_panorama", false);
        if (lastPanoramaEnabled != panoramaEnabled
                || lastPanoramaFps != cfg.animatedPanoramaFps
                || lastPanoramaPan != cfg.animatedPanoramaPanSpeed
                || lastPanoramaZoom != cfg.animatedPanoramaZoom) {
            AnimatedPanorama.enabled = panoramaEnabled;
            AnimatedPanorama.animFps = cfg.animatedPanoramaFps;
            AnimatedPanorama.panDegPerSec = cfg.animatedPanoramaPanSpeed;
            AnimatedPanorama.zoom = cfg.animatedPanoramaZoom / 100.0f;
            AnimatedPanorama.reset();
            lastPanoramaEnabled = panoramaEnabled;
            lastPanoramaFps = cfg.animatedPanoramaFps;
            lastPanoramaPan = cfg.animatedPanoramaPanSpeed;
            lastPanoramaZoom = cfg.animatedPanoramaZoom;
        }
        scale = Math.max(0.3f, Math.min(Math.min(width * 0.94f / W, height * 0.9f / H) * cfg.uiScale / 100f,
                Math.min(width * 0.98f / W, height * 0.98f / H)));
        pw = W * scale;
        ph = H * scale;
        ox = Math.round((width - pw) / 2f);
        oy = Math.round((height - ph) / 2f);

        // Panorama pilihan pengguna tetap diutamakan; selain itu tampil adegan luar angkasa.
        boolean panorama = AnimatedPanorama.render(g);
        boolean scene3d = MenuBackgrounds.current() == MenuBackgrounds.Choice.SCENE;
        shaderBackground = false;
        if (!panorama && scene3d && SpaceScene.scene() == 3) {
            MenuBackdrop.draw(g, width, height, now, false, dt);
        } else if (!panorama) {
            // tiap pilihan latar punya adegan 3D sendiri (4 badai, 5 cyber, 6 galaksi)
            int look = scene3d ? SpaceScene.scene() : 3 + MenuBackgrounds.current().ordinal();
            float mx = mouseX / (float) Math.max(1, width) - 0.5f;
            float my = mouseY / (float) Math.max(1, height) - 0.5f;
            shaderBackground = SpaceRenderer.draw(ox + 84f * scale, oy + 264f * scale, scale, mx, my,
                    now, cfg.animations, look, SpaceScene.sincePet());
            if (!shaderBackground) {
                // Cadangan kalau shader tidak didukung.
                if (scene3d) SpaceScene.draw(g, width, height, Math.round(ox + 84f * scale),
                        Math.round(oy + 264f * scale), scale, mx, my, now, cfg.animations);
                else MenuBackgrounds.draw(g, width, height, now);
            }
        }

        boolean toMenu = warpAction == 0 || warpAction == 1;
        float progress = warpAction < 0 ? 0f : Math.min(1f, (now - warpStart) / (toMenu ? MOVE_MS : warpAction == 3 ? ZOOM_MS : 380f));
        float back = returning ? Math.min(1f, (now - openedAt) / MOVE_MS) : 1f;
        float move = toMenu ? SelectMenu.ease(progress) : 1f - SelectMenu.ease(back);
        float walking = toMenu ? progress : (returning && back < 1f ? back : 0f);
        // ruang nebula digambar di atas adegan, lalu UI title disembunyikan saat berpindah
        SelectMenu.transition(g, width, height, move, now);
        boolean leaving = move > 0.12f;

        lastMouseX = mouseX;
        lastMouseY = mouseY;
        ui.begin(g, lx(mouseX), ly(mouseY), now, dt);
        float open = ui.spring("open", 1f, 150f, 12f, 0f);
        ui.inputEnabled = Math.abs(open - 1f) < 0.08f;
        Draw.alpha = Math.max(0f, Math.min(1f, open * 1.6f));
        float pop = 0.9f + 0.1f * Math.max(0f, open);

        g.pose().pushMatrix();
        try {
            g.pose().translate(ox + pw / 2f, oy + ph / 2f);
            g.pose().scale(scale * pop, scale * pop);
            g.pose().translate(-W / 2f, -H / 2f);
            if (!leaving) content();
        } finally {
            g.pose().popMatrix();
            Draw.alpha = 1f;
        }
        ui.end();

        effects.draw(g, now);

        g.nextStratum();
        float unzoom = unzoomAt == 0L ? 1f : (now - unzoomAt) / ZOOM_MS;
        if (warpAction == 3) {
            holoZoom(g, SelectMenu.ease(progress));
        } else if (unzoom < 1f) {
            holoZoom(g, 1f - SelectMenu.ease(unzoom));
        } else if (!returning) {
            float fade = 1f - SelectMenu.ease((now - openedAt) / 350f);
            if (fade > 0f) g.fill(0, 0, width, height, Math.round(fade * 255) << 24 | 0x0A0716);
        }
        if (warpAction != 3 && unzoom >= 1f) {
            SelectMenu.setWalk((float) Math.sin(walking * Math.PI));
            renderPlayer(g, move, now);
            SelectMenu.setWalk(0f);
        }

        if (warpAction >= 0 && progress >= 1f) {
            int next = warpAction;
            warpAction = -1;
            leftForMenu = next < 2;
            leftForOptions = next == 3 && NebulaConfig.get().animations;
            action(next);
        }
    }

    /** Monitor membesar dari tempatnya sampai menutup layar, lalu Options Minecraft terbuka. */
    private void holoZoom(GuiGraphics g, float t) {
        int[] m = monitor();
        float x = (ox + m[0] * scale) * (1 - t), y = (oy + m[1] * scale) * (1 - t);
        float w = m[2] * scale + (width - m[2] * scale) * t;
        float h = m[3] * scale + (height - m[3] * scale) * t;
        HoloShader.draw(x, y, w, h, 1f, t);
        // hologram memadat menjadi layar asli sambil membesar
        float holo = 1f - SelectMenu.ease((t - 0.25f) / 0.6f);
        MiniOptions.draw(g, x, y, w, h, width, height, holo);
        if (holo > 0.02f) {
            long now = System.currentTimeMillis();
            for (int i = 0; i < 5; i++) { // irisan glitch dan garis pindai
                int sy = Math.round(y + (float) ((now / 90.0 + i * 0.237) % 1.0) * h);
                int shift = (int) (Math.sin(now / 37.0 + i * 2.1) * 9 * holo);
                g.fill(Math.round(x) + shift, sy, Math.round(x + w) + shift, sy + 1 + i % 2,
                        Math.round(holo * 120) << 24 | (i % 2 == 0 ? 0x69DFFF : 0xC79BFF));
            }
        }
        float flash = 1f - Math.min(1f, Math.abs(t - 0.82f) / 0.18f);
        if (flash > 0f) g.fill(0, 0, width, height, Math.round(flash * 90) << 24 | 0xBFF3FF);
    }

    /** Monitor hologram dalam koordinat desain: {x, y, lebar, tinggi}, serasio dengan layar. */
    private int[] monitor() {
        int h = 58;
        int w = Math.max(80, Math.min(136, Math.round(h * width / (float) Math.max(1, height))));
        int y = 5 + (int) Math.round(Math.sin(System.currentTimeMillis() / 700.0) * 2);
        return new int[] { 24, y, w, h };
    }

    /** Kotak karakter di title screen: {x, y, lebar, tinggi}. */
    private int[] titleBox() {
        return new int[] { Math.round(ox + 26f * scale), Math.round(oy + 69f * scale),
                Math.max(1, Math.round(116f * scale)), Math.max(1, Math.round(202f * scale)) };
    }

    /** Saat transisi, karakter meluncur mulus ke posisinya di layar pilih dunia/server. */
    private void renderPlayer(GuiGraphics g, float move, long now) {
        int[] a = titleBox(), b = SelectMenu.playerBox(width, height);
        if (width - SelectMenu.panelWidth(width) < 70) b = a;
        int[] r = new int[4];
        for (int i = 0; i < 4; i++) r[i] = Math.round(a[i] + (b[i] - a[i]) * move);
        float yaw = previewYaw + (-20f - previewYaw) * move
                + (float) Math.sin(move * Math.PI) * 55f;
        try {
            if (shaderBackground && NebulaConfig.get().animations && !JourneyShader.broken()) {
                boolean warping = warpAction == 0 || warpAction == 1;
                float suit = warping || (returning && now - openedAt < 800L) ? JourneyShader.suitTime() : 0f;
                JourneyShader.menuCharacter(r[0], r[1], r[2], r[3], yaw, suit, warping ? -1L : cheerStart);
                return;
            }
            SelectMenu.renderPlayer(g, r[0], r[1], r[2], r[3], yaw, warpAction >= 0 && warpAction < 2 ? warpStart : cheerStart, now);
        } catch (Throwable failure) {
            NebulaClient.LOGGER.warn("Title screen player preview unavailable", failure);
        }
    }

    /** Monitor kecil berisi tampilan Options asli: sentuh untuk zoom masuk. */
    private void hologram() {
        long now = System.currentTimeMillis();
        int[] m = monitor();
        int x = m[0], y = m[1], w = m[2], h = m[3];
        float hv = ui.anim("holo", ui.hover(x, y, w, h) ? 1f : 0f, 14f);
        HoloShader.draw(ox + x * scale, oy + y * scale, w * scale, h * scale, hv, 0f);
        MiniOptions.draw(ui.g, x, y, w, h, width, height, 1f);
        for (int line = (int) (now / 90 % 4); line < h; line += 4) {
            Draw.rect(ui.g, x, y + line, w, 1, Draw.argb(0x9FEAFF, 0.07f));
        }
        if (now % 3200L < 140L) { // gangguan sinyal sesekali
            int gy = y + (int) (now / 17 % (h - 4));
            Draw.rect(ui.g, x + 3, gy, w, 2, Draw.argb(0xC79BFF, 0.55f));
            Draw.rect(ui.g, x - 3, gy + 3, w, 1, Draw.argb(0x69DFFF, 0.55f));
        }
        if (ui.tap("holo:options", x, y, w, h) && warpAction < 0) {
            if (NebulaConfig.get().animations) {
                warpAction = 3;
                warpStart = now;
                TitleAudio.play("holo_open", 1f);
            } else {
                action(3);
            }
        }
        if (ui.button("bg:open", 24, 292, 80, 20, "Latar", false) && warpAction < 0) {
            Minecraft.getInstance().setScreen(new BackgroundPickerScreen(this));
        }
    }

    /** Kristal melayang yang bisa dikumpulkan; muncul lagi setelah beberapa detik. */
    private void floatingCrystals() {
        int[][] at = { { 172, 80 }, { 448, 52 }, { 452, 228 } };
        long now = System.currentTimeMillis();
        for (int i = 0; i < at.length; i++) {
            if (now - crystalTaken[i] < 5000) continue;
            int cx = at[i][0], cy = at[i][1] + (int) Math.round(Math.sin(now / 520.0 + i * 2) * 4);
            Draw.glow(ui.g, cx - 6, cy - 8, 12, 16, 6, ui.theme.accent(), 0.35f);
            for (int row = -9; row <= 9; row++) {
                int half = (int) Math.round((9 - Math.abs(row)) * 0.65);
                Draw.rect(ui.g, cx - half, cy + row, half + 1, 1,
                        Draw.argb(row < 0 ? ui.theme.accent2() : ui.theme.accent(), 0.95f));
            }
            if (ui.tap("crystal:" + i, cx - 12, cy - 13, 24, 26)) {
                crystalTaken[i] = now;
                crystals++;
                cheerStart = now;
                JourneyShader.hello();
            }
        }
        if (crystals > 0) ui.text("Kristal: " + crystals, 110, 298, Ui.DIM);
    }

    private void content() {
        Minecraft mc = Minecraft.getInstance();

        // Subtle glass frame gives the Bedrock-style player preview its own visual anchor.
        // Keep the model fully visible and leave breathing room around its silhouette.

        // Sentuh drone di adegan untuk mengajaknya bermain.
        if (ui.tap("scene:pet", 0, 62, 210, 225)) {
            if (SpaceScene.tapPet(lastMouseX, lastMouseY)) TitleAudio.play("drone", 1f);
        }
        hologram();
        floatingCrystals();

        // Player preview remains on the left. Center the small logo above the client info.
        Logo.draw(ui.g, 310, 5, 20, true);

        // Compact identity text, centered at the top with no box or background.
        ui.g.pose().pushMatrix();
        ui.g.pose().translate(310, 30);
        ui.g.pose().scale(0.68f, 0.68f);
        ui.textCentered("NEBULA CLIENT", 0, 0, Ui.LIGHT_MODE ? ui.accent() : Draw.argb(ui.theme.accent2(), 0.82f));
        ui.g.pose().popMatrix();
        ui.g.pose().pushMatrix();
        ui.g.pose().translate(310, 44);
        ui.g.pose().scale(0.58f, 0.58f);
        ui.textCentered("v" + Pages.version() + " · FABRIC 1.21.11", 0, 0,
                Ui.DIM);
        ui.g.pose().popMatrix();

        // A compact central glass surface lifts the Minecraft actions out of the dark backdrop.
        // It stays visually lighter than the right quick-menu panel and does not box the logo.
        ui.panel(212, 116, 196, 126, 15);

        // Core Minecraft actions sit in the open center area, separate from Nebula shortcuts.
        String[] coreMenu = { "Singleplayer", "Multiplayer", "Mods" };
        for (int i = 0; i < coreMenu.length; i++) {
            int y = 130 + i * 34;
            boolean hovered = ui.hover(226, y, 168, 27);
            float hv = ui.anim("center-menu:" + i, hovered ? 1f : 0f, 14f);
            if (ui.glass) {
                // Use the same glass pipeline as Nebula panels so transparency, frost,
                // strength, chromatic edge treatment and animation settings stay consistent.
                Draw.glassRound(ui.g, 226, y, 168, 27, ui.shapeRadius(8),
                        Draw.argb(ui.theme.accent(), 0.22f + 0.16f * hv));
                Draw.glassOutline(ui.g, 226, y, 168, 27, ui.shapeRadius(8),
                        Draw.argb(0xFFFFFF, 0.28f + 0.16f * hv));
            } else {
                Draw.roundGradient(ui.g, 226, y, 168, 27, ui.shapeRadius(8),
                        Draw.argb(ui.theme.accent(), 0.24f + 0.16f * hv),
                        Draw.argb(ui.theme.accent2(), 0.14f + 0.10f * hv));
                Draw.outline(ui.g, 226, y, 168, 27, ui.shapeRadius(8),
                        Draw.argb(0xFFFFFF, 0.20f + 0.16f * hv));
            }
            ui.textCentered(coreMenu[i], 310, y + 9, Ui.TEXT);
            if (ui.tap("center-menu:" + i, 226, y, 168, 27) && warpAction < 0) {
                // Masuk world atau server diawali transisi meluncur.
                if (i < 2 && NebulaConfig.get().animations) {
                    warpAction = i;
                    warpStart = System.currentTimeMillis();
                    JourneyShader.suit(true);
                } else {
                    action(i);
                }
            }
        }

        // Slightly narrower and shorter right navigation panel.
        ui.panel(484, 18, 124, 284, 16);
        ui.text("NEBULA", 495, 27, Ui.TEXT);
        ui.text("QUICK MENU", 495, 43, Ui.DIM);
        Draw.roundGradient(ui.g, 495, 56, 102, 1, 1,
                Draw.argb(0xFFFFFF, 0.22f), Draw.argb(ui.theme.accent(), 0.10f));

        String[] menu = {
                "Game Options", "Quit Game", "Nebula Client", "Visual",
                "Cosmetics", "Premium", "Nebula Settings", "Music", "Live Stream"
        };
        for (int i = 0; i < menu.length; i++) {
            int y = 62 + i * 26;
            boolean hovered = ui.hover(493, y, 106, 24);
            float hv = ui.anim("right-menu:" + i, hovered ? 1f : 0f, 14f);
            if (ui.glass) {
                Draw.glassRound(ui.g, 493, y, 106, 24, ui.shapeRadius(7),
                        Draw.argb(ui.theme.accent(), 0.16f + 0.13f * hv));
                Draw.glassOutline(ui.g, 493, y, 106, 24, ui.shapeRadius(7),
                        Draw.argb(0xFFFFFF, 0.10f + 0.12f * hv));
            } else {
                Draw.roundGradient(ui.g, 493, y, 106, 24, ui.shapeRadius(7),
                        Draw.argb(ui.theme.accent(), 0.16f + 0.13f * hv),
                        Draw.argb(ui.theme.accent2(), 0.07f + 0.08f * hv));
                Draw.outline(ui.g, 493, y, 106, 24, ui.shapeRadius(7),
                        Draw.argb(0xFFFFFF, 0.10f + 0.12f * hv));
            }
            ui.text(menu[i], 500, y + 8, Ui.TEXT);
            ui.text("›", 588, y + 6, Ui.LIGHT_MODE ? ui.accent() : Draw.argb(ui.theme.accent2(), 0.95f));
            if (ui.tap("right-menu:" + i, 493, y, 106, 24)) {
                if (i <= 1) action(i + 3);
                else if (i == 7) openLyricsHub(Minecraft.getInstance());
                else if (i == 8) openLiveStream(Minecraft.getInstance());
                else quickAction(switch (i) {
                    case 2 -> 0;
                    case 3 -> 1;
                    case 4 -> 2;
                    case 5 -> 3;
                    case 6 -> 4;
                    default -> 5;
                });
            }
        }
        ui.textCentered("NEBULA", 542, 296, Ui.DIM);
    }

    private static String mcVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft")
                .map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("");
    }

    private void quickAction(int index) {
        Minecraft mc = Minecraft.getInstance();
        try {
            // Route each shortcut to a real page in the existing unified Nebula screen.
            // Cosmetics currently shares the Player page until its dedicated page is exposed.
            NebulaConfig cfg = NebulaConfig.get();
            cfg.lastPage = switch (index) {
                case 1 -> "CYBERSPACE";
                case 2 -> "COSMETIC";
                case 3 -> "PREMIUM_LICENSE";
                case 4 -> "SETTINGS";
                default -> "HOME";
            };
            mc.setScreen(new NebulaScreen(UiMode.MOD_MENU, this));
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Could not open Nebula quick menu", e);
        }
    }

    private void openLiveStream(Minecraft mc) {
        try {
            Class<?> screenClass = Class.forName("dev.nebulamusicmusic.gui.StreamBridgeScreen");
            mc.setScreen((Screen) screenClass.getConstructor(Screen.class).newInstance(this));
        } catch (Throwable error) {
            NebulaClient.LOGGER.warn("Could not open Live Stream", error);
        }
    }

    private void openLyricsHub(Minecraft mc) {
        try {
            Class<?> hubClass = Class.forName("dev.nebulamusicmusic.gui.NebulaHubScreen");
            Screen hub = (Screen) hubClass.getConstructor(Screen.class).newInstance(this);
            mc.setScreen(hub);
        } catch (Throwable error) {
            NebulaClient.LOGGER.warn("Could not open the bundled Nebula Music Hub", error);
        }
    }

    private void action(int i) {
        Minecraft mc = Minecraft.getInstance();
        try {
            switch (i) {
                case 0 -> mc.setScreen(new SelectWorldScreen(this));
                case 1 -> mc.setScreen(new JoinMultiplayerScreen(this));
                case 2 -> openMods(mc);
                case 3 -> mc.setScreen(new OptionsScreen(this, mc.options));
                case 4 -> mc.stop();
                default -> mc.stop();
            }
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Could not open screen from Nebula title", e);
        }
    }

    /** Opens Mod Menu's mod list when installed (via reflection, never a hard dependency). */
    private void openMods(Minecraft mc) {
        try {
            Class<?> c = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            mc.setScreen((Screen) c.getConstructor(Screen.class).newInstance(this));
        } catch (Throwable t) {
            mc.setScreen(new NebulaScreen(UiMode.MOD_MENU, this));
        }
    }

    /** 0..3 adegan 3D (observatorium, aurora, asteroid, polos), 4 badai, 5 cyber, 6 galaksi. */
    private int backgroundStyle() {
        if (NebulaConfig.get().moduleStates.getOrDefault("animated_panorama", false)) return 3;
        return MenuBackgrounds.current() == MenuBackgrounds.Choice.SCENE
                ? SpaceScene.scene() : 3 + MenuBackgrounds.current().ordinal();
    }

    /** Sentuhan di luar tombol, panel, monitor, dan drone. */
    private boolean onBackground(double sx, double sy) {
        double x = lx(sx), y = ly(sy);
        int[] m = monitor();
        boolean panel = (x >= 212 && x < 408 && y >= 116 && y < 242) || (x >= 484 && x < 608 && y >= 18 && y < 302);
        boolean holo = x >= m[0] && x < m[0] + m[2] && y >= m[1] && y < m[1] + m[3];
        boolean picker = x >= 24 && x < 104 && y >= 292 && y < 312;
        return !panel && !holo && !picker && !SpaceScene.nearPet(sx, sy);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (warpAction >= 0) return true;
        int[] b = titleBox();
        if (event.button() == 0 && event.x() >= b[0] && event.x() < b[0] + b[2]
                && event.y() >= b[1] && event.y() < b[1] + b[3]) {
            previewDragging = true;
            dragDistance = 0;
            if (doubleClick) previewYaw = -20f;
            return true;
        }
        if (event.button() == 0) {
            dev.nebula.client.ui.menu.NebulaBackdropRenderer.tap(event.x(), event.y());
            if (onBackground(event.x(), event.y())) {
                int style = backgroundStyle();
                effects.add(event.x(), event.y(), 0x9FEAFF, style);
                TitleAudio.background(style, (float) (event.y() / Math.max(1, height)));
            }
            ui.press(lx(event.x()), ly(event.y()));
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (previewDragging) {
            previewYaw += (float) dragX * 2.5f;
            dragDistance += Math.abs(dragX) + Math.abs(dragY);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (previewDragging && dragDistance < 4) {
            cheerStart = System.currentTimeMillis(); // disentuh: karakter bersorak
            JourneyShader.hello();
            effects.add(event.x(), event.y(), 0xFFD86B);
        }
        previewDragging = false;
        ui.release();
        return true;
    }
}
