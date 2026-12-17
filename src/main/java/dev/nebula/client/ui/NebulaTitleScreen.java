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
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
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
    private static PlayerModel previewModel;
    private boolean draggingPreview;
    private double lastPreviewDragX;
    private float previewYaw;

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

        MenuBackdrop.draw(g, width, height, now, false, dt);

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
        Minecraft mc = Minecraft.getInstance();

        // Left: player skin stays on the left; the Nebula logo is small above it.
        Logo.draw(ui.g, 88, 22, 32, true);
        renderProfilePreview(mc);

        // Center-top: tiny, centered client identity with no background or container.
        ui.g.pose().pushMatrix();
        ui.g.pose().translate(310, 13);
        ui.g.pose().scale(0.72f, 0.72f);
        ui.textCentered("NEBULA CLIENT", 0, 0, Draw.argb(ui.theme.accent2(), 0.82f));
        ui.g.pose().popMatrix();
        ui.g.pose().pushMatrix();
        ui.g.pose().translate(310, 25);
        ui.g.pose().scale(0.62f, 0.62f);
        ui.textCentered("v" + Pages.version() + " · FABRIC 1.21.11", 0, 0,
                Draw.argb(0xC5B8E4, 0.54f));
        ui.g.pose().popMatrix();

        // The only framed area on this screen is the right navigation panel.
        ui.panel(476, 12, 132, 296, 18);
        ui.text("NEBULA", 490, 22, Draw.argb(0xE8DFFF, 0.98f));
        ui.text("QUICK MENU", 490, 36, Draw.argb(ui.theme.accent2(), 0.82f));
        Draw.roundGradient(ui.g, 490, 50, 104, 1, 1,
                Draw.argb(0xFFFFFF, 0.22f), Draw.argb(ui.theme.accent(), 0.10f));

        String[] menu = {
                "Singleplayer", "Multiplayer", "Mods", "Game Options", "Quit Game",
                "Nebula Client", "Visual", "Cosmetics", "Premium", "Nebula Settings"
        };
        for (int i = 0; i < menu.length; i++) {
            int y = 56 + i * 24;
            boolean hovered = ui.hover(488, y, 108, 21);
            float hv = ui.anim("right-menu:" + i, hovered ? 1f : 0f, 14f);
            Draw.roundGradient(ui.g, 488, y, 108, 21, 7,
                    Draw.argb(ui.theme.accent(), 0.16f + 0.13f * hv),
                    Draw.argb(ui.theme.accent2(), 0.07f + 0.08f * hv));
            Draw.outline(ui.g, 488, y, 108, 21, 7,
                    Draw.argb(0xFFFFFF, 0.10f + 0.12f * hv));
            ui.text(menu[i], 495, y + 6, Ui.TEXT);
            ui.text("›", 585, y + 4, Draw.argb(ui.theme.accent2(), 0.95f));
            if (ui.tap("right-menu:" + i, 488, y, 108, 21)) {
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
        ui.textCentered("NEBULA", 542, 296, Draw.argb(0xA99BC7, 0.58f));
    }

    private void renderProfilePreview(Minecraft mc) {
        try {
            var profile = mc.getGameProfile();
            UUID profileId = profile.id();
            if (!profileId.equals(previewProfileId)) {
                previewProfileId = profileId;
                previewSkin = DefaultPlayerSkin.get(profile);
                previewSkinRequested = false;
                previewModel = null;
            }

            if (!previewSkinRequested) {
                previewSkinRequested = true;
                mc.getSkinManager().get(profile).thenAccept(result ->
                        mc.execute(() -> result.ifPresent(skin -> previewSkin = skin)));
            }

            PlayerSkin skin = previewSkin != null ? previewSkin : DefaultPlayerSkin.get(profile);
            if (previewModel == null) {
                previewModel = new PlayerModel(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
            }

            // Bedrock-style inspection: drag horizontally to turn the player; idle sway resumes when released.
            float idleYaw = (float) Math.sin(ui.now * 0.00045) * 0.10f;
            float yaw = previewYaw + (draggingPreview ? 0.0f : idleYaw);
            ui.g.submitSkinRenderState(previewModel, skin.body().texturePath(),
                    76.0f, 0.08f, yaw, 0.0f, 20, 54, 158, 292);
        } catch (Throwable previewFailure) {
            // Keep the menu functional if a graphics backend cannot submit the 3D skin.
            NebulaClient.LOGGER.warn("Title screen player skin preview unavailable", previewFailure);
        }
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
        double x = lx(event.x());
        double y = ly(event.y());
        if (event.button() == 0 && x >= 20 && x <= 158 && y >= 54 && y <= 292) {
            draggingPreview = true;
            lastPreviewDragX = event.x();
            return true;
        }
        if (event.button() == 0) ui.press(x, y);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingPreview && event.button() == 0) {
            previewYaw += (float) (dragX / Math.max(0.3f, scale)) * 0.018f;
            lastPreviewDragX = event.x();
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingPreview = false;
        ui.release();
        return true;
    }
}
