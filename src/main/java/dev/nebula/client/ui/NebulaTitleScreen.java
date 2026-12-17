package dev.nebula.client.ui;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.layout.Layout;
import dev.nebula.client.ui.pages.Pages;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.MenuBackdrop;
import dev.nebula.client.ui.render.Logo;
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

        MenuBackdrop.draw(g, width, height, now, false);

        scale = Math.max(0.3f, Math.min(Math.min(width * 0.94f / W, height * 0.9f / H) * cfg.uiScale / 100f,
                Math.min(width * 0.98f / W, height * 0.98f / H)));
        pw = W * scale;
        ph = H * scale;
        ox = Math.round((width - pw) / 2f);
        oy = Math.round((height - ph) / 2f);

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
        ui.end();
    }

    private void content() {
        // Three-column title composition: visible player skin, central game actions,
        // and a dedicated Nebula quick menu. All surfaces use the shared glass theme.
        ui.panel(12, 12, 164, 296, 18);
        Draw.radial(ui.g, 94, 112, 92, ui.theme.accent(), 0.22f);
        ui.textCentered("PLAYER", 94, 24, Draw.argb(0xE8DFFF, 0.78f));

        // Show the active player's real skin face instead of replacing the character
        // area with an oversized logo. The layered face keeps the skin recognizable.
        var player = Minecraft.getInstance().player;
        if (player != null) {
            var skin = player.getSkin();
            var texture = skin.body().texturePath();
            Draw.glow(ui.g, 58, 62, 72, 72, 18, ui.theme.accent(), 0.30f);
            Draw.round(ui.g, 58, 62, 72, 72, 16, Draw.argb(ui.theme.bgBottom(), 0.78f));
            ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture,
                    62, 66, 8, 8, 64, 64, 8, 8, 64, 64);
            ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture,
                    62, 66, 40, 8, 64, 64, 8, 8, 64, 64);
            Draw.outline(ui.g, 58, 62, 72, 72, 16, Draw.argb(0xFFFFFF, 0.30f));
            ui.textCentered(player.getName().getString(), 94, 148, Ui.TEXT);
        } else {
            Logo.draw(ui.g, 94, 96, 78, false);
            ui.textCentered("NEBULA", 94, 148, Ui.TEXT);
        }

        Draw.roundGradient(ui.g, 40, 180, 108, 1, 1,
                Draw.argb(0xFFFFFF, 0.25f), Draw.argb(ui.theme.accent(), 0.12f));
        ui.textCentered("NEBULA CLIENT", 94, 194, Draw.argb(ui.theme.accent2(), 0.98f));
        ui.textCentered("v" + Pages.version(), 94, 211, Draw.argb(0xA99BC7, 0.76f));
        ui.chip("FABRIC", 68, 238, true);
        ui.textCentered("F12  ·  CLIENT MENU", 94, 278, Draw.argb(0xA99BC7, 0.62f));

        // Keep the middle intentionally open so the world/backdrop breathes.
        // All game and Nebula navigation lives together in the right-side panel.
        ui.panel(458, 12, 150, 296, 18);
        ui.text("NEBULA", 474, 22, Draw.argb(0xE8DFFF, 0.98f));
        ui.text("QUICK MENU", 474, 36, Draw.argb(ui.theme.accent2(), 0.82f));
        Draw.roundGradient(ui.g, 474, 50, 118, 1, 1,
                Draw.argb(0xFFFFFF, 0.22f), Draw.argb(ui.theme.accent(), 0.10f));

        String[] menu = {
                "Singleplayer", "Multiplayer", "Mods", "Game Options", "Quit Game",
                "Nebula Client", "Visual", "Cosmetics", "Premium", "Nebula Settings"
        };
        for (int i = 0; i < menu.length; i++) {
            int y = 58 + i * 24;
            boolean hovered = ui.hover(472, y, 122, 21);
            float hv = ui.anim("right-menu:" + i, hovered ? 1f : 0f, 14f);
            Draw.roundGradient(ui.g, 472, y, 122, 21, 7,
                    Draw.argb(ui.theme.accent(), 0.16f + 0.13f * hv),
                    Draw.argb(ui.theme.accent2(), 0.07f + 0.08f * hv));
            Draw.outline(ui.g, 472, y, 122, 21, 7,
                    Draw.argb(0xFFFFFF, 0.10f + 0.12f * hv));
            ui.text(menu[i], 481, y + 6, Ui.TEXT);
            ui.text("›", 582, y + 4, Draw.argb(ui.theme.accent2(), 0.95f));
            if (ui.tap("right-menu:" + i, 472, y, 122, 21)) {
                if (i <= 4) action(i == 3 ? 3 : i);
                else quickAction(switch (i) {
                    case 5 -> 0;
                    case 6 -> 1;
                    case 7 -> 2;
                    case 8 -> 3;
                    default -> 4;
                });
            }
        }
        ui.textCentered("NEBULA EXPERIENCE", 533, 296, Draw.argb(0xA99BC7, 0.58f));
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
                case 2 -> "PLAYER";
                case 3 -> "PREMIUM_LICENSE";
                case 4 -> "SETTINGS";
                default -> "HOME";
            };
            mc.setScreen(new NebulaScreen(UiMode.MOD_MENU, this));
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Could not open Nebula quick menu", e);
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
        if (event.button() == 0) ui.press(lx(event.x()), ly(event.y()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        ui.release();
        return true;
    }
}
