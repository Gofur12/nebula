package dev.nebula.client.ui;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.layout.Layout;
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
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin;
import java.util.UUID;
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
    private static UUID previewProfileId;
    private static volatile PlayerSkin previewSkin;
    private static volatile boolean previewSkinRequested;
    private PlayerSkinWidget previewWidget;
    private boolean previewInteracting;
    private long warpStart;
    private int warpAction = -1;
    private int lastMouseX, lastMouseY;
    private boolean lastPanoramaEnabled;
    private int lastPanoramaFps = -1, lastPanoramaPan = -1, lastPanoramaZoom = -1;

    public NebulaTitleScreen() {
        super(Component.literal("Nebula Client"));
    }

    @Override public boolean shouldCloseOnEsc() { return false; }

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
        if (!panorama && SpaceScene.scene() == 3) {
            MenuBackdrop.draw(g, width, height, now, false, dt);
        } else if (!panorama && !SpaceRenderer.draw(ox + 84f * scale, oy + 264f * scale, scale,
                mouseX / (float) Math.max(1, width) - 0.5f, mouseY / (float) Math.max(1, height) - 0.5f,
                now, cfg.animations, SpaceScene.scene(), SpaceScene.sincePet())) {
            // Cadangan 2D kalau shader tidak didukung.
            SpaceScene.draw(g, width, height, Math.round(ox + 84f * scale), Math.round(oy + 264f * scale), scale,
                    mouseX / (float) Math.max(1, width) - 0.5f, mouseY / (float) Math.max(1, height) - 0.5f,
                    now, cfg.animations);
        }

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
            content();
        } finally {
            g.pose().popMatrix();
            Draw.alpha = 1f;
        }
        if (warpAction < 0) renderProfilePreview(g, mouseX, mouseY, partialTick);
        ui.end();

        if (warpAction >= 0) {
            float progress = Math.min(1f, (now - warpStart) / 550f);
            SpaceScene.warp(g, width, height, progress);
            renderFalling(g, progress, partialTick);
            if (progress >= 1f) {
                int next = warpAction;
                warpAction = -1;
                action(next);
            }
        }
    }

    // Tiga gambar bawaan mod, disusun vertikal dalam satu tekstur.
    private static final net.minecraft.resources.Identifier HOLO_ID = net.minecraft.resources.Identifier
            .fromNamespaceAndPath("nebulaclient", "textures/gui/hologram.png");
    private boolean holoClock;

    /** Layar hologram: tayangan gambar luar angkasa, sentuh untuk jam dan equalizer. */
    private void hologram() {
        if (SpaceScene.scene() == 3) return;
        float t = NebulaConfig.get().animations ? (System.currentTimeMillis() % 600_000L) / 1000f : 0f;
        int y = 8 + Math.round((float) Math.sin(t * 1.1) * 2);
        Draw.round(ui.g, 24, y, 120, 44, 6, Draw.argb(0x69DFFF, 0.14f));
        Draw.outline(ui.g, 24, y, 120, 44, 6, Draw.argb(0x9FEAFF, 0.60f));
        if (ui.tap("scene:holo", 24, 8, 120, 44)) holoClock = !holoClock;
        if (!holoClock) {
            int frame = (int) ((System.currentTimeMillis() / 6000L) % 3);
            ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, HOLO_ID,
                    27, y + 3, 0f, frame * 38f, 114, 38, 114, 114);
            return;
        }
        ui.textCentered(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),
                58, y + 16, 0xFFE4FAFF);
        for (int i = 0; i < 9; i++) {
            int bar = 4 + (int) (Math.abs(Math.sin(t * (2.1 + i % 3) + i)) * 22);
            Draw.rect(ui.g, 88 + i * 5, y + 36 - bar, 3, bar, Draw.argb(0xC9A8FF, 0.85f));
        }
    }

    private void content() {
        Minecraft mc = Minecraft.getInstance();

        // Subtle glass frame gives the Bedrock-style player preview its own visual anchor.
        // Keep the model fully visible and leave breathing room around its silhouette.

        hologram();
        if (ui.button("scene:next", 18, 292, 132, 20, "Scene: " + SpaceScene.NAMES[SpaceScene.scene()], false))
            SpaceScene.nextScene();
        // Sentuh drone di adegan untuk mengajaknya bermain.
        if (ui.tap("scene:pet", 0, 62, 210, 225)) {
            SpaceScene.tapPet(lastMouseX, lastMouseY);
        }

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

    /**
     * Uses Minecraft's own PlayerSkinWidget, the same vanilla full-body skin preview
     * used by the game UI. It handles both wide/slim models and native drag rotation.
     */
    private void renderProfilePreview(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        try {
            Minecraft mc = Minecraft.getInstance();
            var profile = mc.getGameProfile();
            UUID profileId = profile.id();
            if (!profileId.equals(previewProfileId)) {
                previewProfileId = profileId;
                previewSkin = DefaultPlayerSkin.get(profile);
                previewSkinRequested = false;
                previewWidget = null;
            }

            if (!previewSkinRequested) {
                previewSkinRequested = true;
                mc.getSkinManager().get(profile).thenAccept(result ->
                        mc.execute(() -> result.ifPresent(skin -> previewSkin = skin)));
            }

            if (previewWidget == null) {
                previewWidget = new PlayerSkinWidget(1, 1, mc.getEntityModels(), () -> {
                    PlayerSkin current = previewSkin;
                    return current != null ? current : DefaultPlayerSkin.get(profile);
                });
            }

            int widgetWidth = Math.max(1, Math.round(116f * scale));
            int widgetHeight = Math.max(1, Math.round(202f * scale));
            int widgetX = Math.round(ox + 26f * scale);
            int widgetY = Math.round(oy + 69f * scale);
            // Gentle idle sway: PlayerSkinWidget already owns the vanilla model and drag
            // rotation, so feed it a tiny animated virtual pointer while the user is idle.
            // During an actual drag, keep the real pointer to preserve direct control.
            float idle = (float) (System.nanoTime() / 1_000_000_000.0);
            int idleMouseX = previewInteracting ? mouseX
                    : Math.round(widgetX + widgetWidth * (0.5f + 0.035f * (float) Math.sin(idle * 0.72)));
            int idleMouseY = previewInteracting ? mouseY
                    : Math.round(widgetY + widgetHeight * (0.43f + 0.018f * (float) Math.sin(idle * 1.15)));
            int idleWidgetY = widgetY + Math.round((float) Math.sin(idle * 1.35) * 1.1f);
            previewWidget.setRectangle(widgetWidth, widgetHeight, widgetX, idleWidgetY);
            previewWidget.render(graphics, idleMouseX, idleMouseY, partialTick);
        } catch (Throwable previewFailure) {
            // Keep the menu functional if a graphics backend cannot render the vanilla skin widget.
            NebulaClient.LOGGER.warn("Title screen player skin preview unavailable", previewFailure);
        }
    }

    /** Pemain meluncur menjauh ke tengah portal. */
    private void renderFalling(GuiGraphics g, float progress, float partialTick) {
        if (previewWidget == null) return;
        float size = (1f - progress * 0.75f) * scale;
        int w = Math.max(1, Math.round(116 * size)), h = Math.max(1, Math.round(202 * size));
        float fromX = ox + 84 * scale, fromY = oy + 170 * scale;
        int x = Math.round(fromX + (width / 2f - fromX) * progress) - w / 2;
        int y = Math.round(fromY + (height / 2f - fromY) * progress) - h / 2;
        previewWidget.setRectangle(w, h, x, y);
        // Kursor semu yang berputar membuat badannya berguling pelan.
        double turn = progress * Math.PI * 3;
        previewWidget.render(g, x + w / 2 + (int) (Math.cos(turn) * w * 2),
                y + h / 2 + (int) (Math.sin(turn) * h), partialTick);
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

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (previewWidget != null && previewWidget.mouseClicked(event, doubleClick)) {
            previewInteracting = true;
            return true;
        }
        double x = lx(event.x());
        double y = ly(event.y());
        if (event.button() == 0) ui.press(x, y);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (previewWidget != null && previewWidget.mouseDragged(event, dragX, dragY)) return true;
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (previewWidget != null) previewWidget.mouseReleased(event);
        previewInteracting = false;
        ui.release();
        return true;
    }
}
