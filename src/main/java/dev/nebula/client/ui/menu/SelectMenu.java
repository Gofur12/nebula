package dev.nebula.client.ui.menu;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.resources.Identifier;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

/** Layar pilih dunia / server: menu di kiri, skin pemain di kanan, background video berulang. */
public final class SelectMenu {
    private static final long START = System.currentTimeMillis();
    private static PlayerModel wide, slim;
    private static volatile PlayerSkin skin;
    private static boolean skinRequested;
    private static Screen lastScreen;
    private static Object lastSelected;
    private static long cheerAt = -1;
    private static final Ui ui = new Ui();
    private static long lastNanos;
    private static long openedAt;
    private static final long FADE_MS = 350;

    private SelectMenu() {}

    public static boolean applies(Screen s) {
        return s instanceof SelectWorldScreen || s instanceof JoinMultiplayerScreen;
    }

    /** Lebar area menu (piksel GUI). Minimal 320 supaya tombol bawaan tidak terpotong. */
    public static int panelWidth(int screenWidth) {
        return Math.min(screenWidth, Math.max(320, Math.round(screenWidth * 0.58f)));
    }

    public static void draw(Screen s, GuiGraphics g) {
        long now = System.currentTimeMillis();
        int w = s.width, h = s.height;

        VideoBackdrop.draw(g, w, h,
                Identifier.fromNamespaceAndPath("nebula", MenuBackgroundClock.path(now)));

        // Panel memakai kode yang sama dengan UI client: liquid glass, tema, glow,
        // transparansi, blur, dan roundness mengikuti Nebula Settings.
        int panel = panelWidth(w);
        long nano = System.nanoTime();
        float dt = lastNanos == 0 ? 0.016f : (nano - lastNanos) / 1_000_000_000f;
        lastNanos = nano;
        float oldAlpha = Draw.alpha;
        int oldQuality = Draw.quality;
        Draw.alpha = 1f;
        Draw.quality = NebulaConfig.get().quality;
        ui.begin(g, 0, 0, now, dt);
        ui.panel(4, 4, panel - 8, h - 8, 14);
        ui.end();
        Draw.alpha = oldAlpha;
        Draw.quality = oldQuality;

        watchSelection(s, now);
        if (now - openedAt >= FADE_MS) drawSelectPlayer(g, w, h, now); // saat memudar digambar di atas
    }

    private static void watchSelection(Screen s, long now) {
        if (s != lastScreen) {
            lastScreen = s;
            openedAt = now;
            lastSelected = null;
            cheerAt = -1;
        }
        for (GuiEventListener child : s.children()) {
            if (child instanceof AbstractSelectionList<?> list) {
                Object selected = list.getSelected();
                if (selected != null && selected != lastSelected) cheerAt = now;
                lastSelected = selected;
            }
        }
    }

    /** Lapisan transisi di atas widget: memudar dari gelap, karakter tetap terlihat. */
    public static void overlay(Screen s, GuiGraphics g) {
        long now = System.currentTimeMillis();
        if (s != lastScreen || now - openedAt >= FADE_MS) return;
        float t = (now - openedAt) / (float) FADE_MS;
        float a = (1f - t) * (1f - t);
        g.nextStratum();
        g.fill(0, 0, s.width, s.height, Math.round(a * 255) << 24 | 0x0A0716);
        drawSelectPlayer(g, s.width, s.height, now);
    }

    /** Posisi karakter di layar pilih dunia/server: {x, y, lebar, tinggi}. */
    public static int[] playerBox(int w, int h) {
        int left = panelWidth(w), area = w - left;
        int boxH = Math.round(h * 0.68f);
        int boxW = Math.max(1, Math.min(area, Math.round(boxH * 0.8f)));
        return new int[] { left + (area - boxW) / 2, Math.round(h * 0.2f), boxW, boxH };
    }

    private static void drawSelectPlayer(GuiGraphics g, int w, int h, long now) {
        if (w - panelWidth(w) < 70) return; // layar sempit: menu saja
        int[] b = playerBox(w, h);
        renderPlayer(g, b[0], b[1], b[2], b[3], -20f, cheerAt, now);
    }

    /** Skin pemain dengan animasi idle. Dipakai title screen dan layar pilih dunia/server. */
    public static void renderPlayer(GuiGraphics g, int x, int y, int boxW, int boxH,
                                    float yaw, long cheerStart, long now) {
        Minecraft mc = Minecraft.getInstance();
        if (wide == null) {
            wide = new PlayerModel(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
            slim = new PlayerModel(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
        }
        var profile = mc.getGameProfile();
        if (!skinRequested) {
            skinRequested = true;
            mc.getSkinManager().get(profile).thenAccept(r -> mc.execute(() -> r.ifPresent(v -> skin = v)));
        }
        PlayerSkin current = skin != null ? skin : DefaultPlayerSkin.get(profile);
        PlayerModel model = current.model() == PlayerModelType.SLIM ? slim : wide;

        IdlePose p = IdlePose.at((now - START) / 1000f, cheerStart < 0 ? -1f : (now - cheerStart) / 1000f);
        model.head.resetPose();
        model.rightArm.resetPose();
        model.leftArm.resetPose();
        model.rightLeg.resetPose();
        model.leftLeg.resetPose();
        model.head.xRot = p.headX;
        model.head.yRot = p.headY;
        model.rightArm.xRot = p.rightArmX;
        model.rightArm.zRot = p.rightArmZ;
        model.leftArm.xRot = p.leftArmX;
        model.leftArm.zRot = p.leftArmZ;
        model.rightLeg.xRot = p.rightLegX;
        model.leftLeg.xRot = p.leftLegX;

        y -= Math.round(p.bob * boxH / 40f);
        float size = Math.min(0.8f * boxH / 2.125f, 0.9f * boxW / 1.4f);
        g.submitSkinRenderState(model, current.body().texturePath(), size, -5f, yaw, -1.0625f,
                x, y, x + boxW, y + boxH);
    }
}
