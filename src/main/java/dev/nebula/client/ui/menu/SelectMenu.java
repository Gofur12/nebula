package dev.nebula.client.ui.menu;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.journey.JourneyShader;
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
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

/** Layar pilih dunia / server: menu di kiri, skin pemain di kanan, ruang kapal nebula bergerak. */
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
    private static final long FADE_MS = 420;
    private static float walk; // 0..1, langkah kaki saat karakter berpindah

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

        NebulaRoom.draw(now, 1f);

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

        SelectMenuSkin.searchBoxes(s, g);
        watchSelection(s, now);
        if (now - openedAt >= FADE_MS) drawSelectPlayer(g, w, h, now); // saat memudar digambar di atas
    }

    private static void watchSelection(Screen s, long now) {
        if (s != lastScreen) {
            lastScreen = s;
            openedAt = now;
            JourneyShader.ensureSuit();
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
        float a = 1f - ease(t);
        g.nextStratum();
        g.fill(0, 0, panelWidth(s.width), s.height, panelShade(a));
        drawSelectPlayer(g, s.width, s.height, now);
    }

    /** Kurva halus: mulai dan berhenti tanpa hentakan. */
    public static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t * t * t * (t * (t * 6f - 15f) + 10f);
    }

    private static int panelShade(float amount) {
        return Math.round(amount * 230) << 24 | 0x0E0A20;
    }

    /** Transisi title screen ke menu: video memudar masuk dan panel meluncur dari kiri. */
    public static void transition(GuiGraphics g, int w, int h, float amount, long now) {
        if (amount <= 0f) return;
        NebulaRoom.draw(now, amount);
        int panel = panelWidth(w);
        int x = Math.round(-panel * (1f - amount));
        g.fill(x, 0, x + panel, h, panelShade(amount));
    }

    public static void setWalk(float amount) {
        walk = amount;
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
        walk = 0f;
        if (NebulaConfig.get().animations && !JourneyShader.broken()) {
            JourneyShader.menuCharacter(b[0], b[1], b[2], b[3], -20f, JourneyShader.suitTime(), cheerAt);
        } else {
            renderPlayer(g, b[0], b[1], b[2], b[3], -20f, cheerAt, now);
        }
    }

    /** Timpa karakter di framebuffer dengan latar ruang (dipakai sebelum menyalin layar). */
    public static void eraseCharacter(int screenWidth) {
        NebulaRoom.drawRight(System.currentTimeMillis(), panelWidth(screenWidth) / (float) Math.max(1, screenWidth));
    }

    private static PlayerSkin currentSkin() {
        Minecraft mc = Minecraft.getInstance();
        var profile = mc.getGameProfile();
        if (!skinRequested) {
            skinRequested = true;
            mc.getSkinManager().get(profile).thenAccept(r -> mc.execute(() -> r.ifPresent(v -> skin = v)));
        }
        return skin != null ? skin : DefaultPlayerSkin.get(profile);
    }

    public static Identifier skinTexture() {
        return currentSkin().body().texturePath();
    }

    public static boolean slimSkin() {
        return currentSkin().model() == PlayerModelType.SLIM;
    }

    /** Skin pemain dengan animasi idle. Dipakai title screen dan layar pilih dunia/server. */
    public static void renderPlayer(GuiGraphics g, int x, int y, int boxW, int boxH,
                                    float yaw, long cheerStart, long now) {
        renderPlayer(g, x, y, boxW, boxH, yaw, cheerStart, now, 0f, 0f, 0f);
    }

    /** Pose tambahan untuk sinematik; nilai nol mempertahankan pose menu. */
    public static void renderPlayer(GuiGraphics g, int x, int y, int boxW, int boxH,
                                    float yaw, long cheerStart, long now,
                                    float armSpread, float lean, float legBend) {
        renderPlayer(g, x, y, boxW, boxH, yaw, cheerStart, now, armSpread, lean, legBend, 0f, 0f);
    }

    /** Additional head pitch and roll for the portal exit reaction. */
    public static void renderPlayer(GuiGraphics g, int x, int y, int boxW, int boxH,
                                    float yaw, long cheerStart, long now,
                                    float armSpread, float lean, float legBend, float headPitch, float headRoll) {
        Minecraft mc = Minecraft.getInstance();
        if (wide == null) {
            wide = new PlayerModel(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
            slim = new PlayerModel(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
        }
        PlayerSkin current = currentSkin();
        PlayerModel model = current.model() == PlayerModelType.SLIM ? slim : wide;

        IdlePose p = IdlePose.at((now - START) / 1000f, cheerStart < 0 ? -1f : (now - cheerStart) / 1000f);
        model.head.resetPose();
        model.rightArm.resetPose();
        model.leftArm.resetPose();
        model.rightLeg.resetPose();
        model.leftLeg.resetPose();
        model.head.xRot = p.headX + headPitch;
        model.head.yRot = p.headY;
        model.head.zRot += headRoll;
        model.rightArm.xRot = p.rightArmX;
        model.rightArm.zRot = p.rightArmZ;
        model.leftArm.xRot = p.leftArmX;
        model.leftArm.zRot = p.leftArmZ;
        model.rightLeg.xRot = p.rightLegX;
        model.leftLeg.xRot = p.leftLegX;
        model.rightArm.zRot -= armSpread;
        model.leftArm.zRot += armSpread;
        model.rightArm.xRot -= lean;
        model.leftArm.xRot -= lean;
        model.rightLeg.xRot += legBend;
        model.leftLeg.xRot += legBend;
        if (walk > 0f) {
            float step = (float) Math.sin(now / 85.0) * 0.8f * walk;
            model.rightLeg.xRot += step;
            model.leftLeg.xRot -= step;
            model.rightArm.xRot -= step * 0.8f;
            model.leftArm.xRot += step * 0.8f;
        }

        y -= Math.round(p.bob * boxH / 40f);
        float size = Math.min(0.8f * boxH / 2.125f, 0.9f * boxW / 1.4f);
        g.submitSkinRenderState(model, current.body().texturePath(), size, -5f, yaw, -1.0625f,
                x, y, x + boxW, y + boxH);
    }
}
