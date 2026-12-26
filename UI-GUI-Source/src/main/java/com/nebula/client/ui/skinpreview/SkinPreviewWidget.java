package com.nebula.client.ui.skinpreview; // TODO: sesuaikan dengan package client kamu

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Preview skin / player 3D ala Bedrock untuk Java Edition.
 *
 * Target : Fabric, Minecraft 1.21.11, Java 21, Mojang mappings.
 *
 * Fitur  :
 *  - Dirender langsung dari PlayerModel (tanpa entity/world), jadi jalan di main menu juga.
 *  - Drag kiri = putar 360° (halus + inertia setelah dilepas). Double click = reset ke posisi awal.
 *  - Animasi idle berlapis: napas, bahu naik-turun, ayunan lengan, geser berat badan,
 *    kepala menoleh pelan + (opsional) mengikuti kursor, goyang torso, intro putar masuk.
 *  - Bayangan lantai lembut di bawah kaki.
 *  - Latar Liquid Glass (LiquidGlassPanel) yang bisa diganti lewat setBackdrop(...).
 *  - Slim (Alex) / Wide (Steve) otomatis mengikuti skin.
 *
 * Cara pakai: lihat SkinPreviewDemoScreen.
 */
public final class SkinPreviewWidget {

    // ============ Tuning (silakan diutak-atik) ============
    private static final float DEFAULT_YAW   = 24f;      // sudut awal (derajat), sedikit miring 3/4 view
    private static final float DEFAULT_PITCH = -4f;
    private static final float FRONT_YAW     = 0f;       // yaw saat karakter menghadap layar (untuk head-follow)
    private static final float Y_PIVOT       = -1.0625f; // sama dengan PlayerSkinWidget vanilla
    private static final float MODEL_FIT     = 0.97f / 2.125f;
    private static final float FEET_OFFSET   = 0.456f;   // posisi kaki dari tengah panel (fraksi tinggi) buat bayangan
    private static final float INTRO_SECONDS = 1.1f;
    private static final double TAU          = Math.PI * 2.0;

    // ============ Layout ============
    private int x, y, w, h;

    // ============ Skin & model ============
    private final Supplier<PlayerSkin> skinSupplier;
    private EntityModelSet bakedFrom;
    private Rig wide, slim;

    // ============ Opsi ============
    private float sensitivity = 1.35f;   // derajat per piksel GUI
    private boolean allowPitch = false;  // drag vertikal untuk miring (Bedrock: tidak)
    private boolean followCursor = true; // kepala melirik kursor saat menghadap layar
    private boolean floorShadow = true;
    private boolean outerLayers = true;  // jacket/sleeve/pants/hat
    private float autoRotateDegPerSec = 0f;

    // ============ State ============
    private double time;
    private long lastFrameNanos, lastDragNanos, lastClickMs;
    private float introT;
    private boolean dragging;
    private float yawTarget = DEFAULT_YAW, yawShown = DEFAULT_YAW, yawVel;
    private float pitchTarget = DEFAULT_PITCH, pitchShown = DEFAULT_PITCH;
    private float calm = 1f;             // bobot goyang idle (0 saat di-drag / masih berputar)
    private float lookYaw, lookPitch;    // radian, sudah dihaluskan

    // ============ Backdrop (Liquid Glass) ============
    private Backdrop backdrop = new LiquidGlassPanel();
    private float focus;                 // 0..1, naik saat hover / drag

    public SkinPreviewWidget(Supplier<PlayerSkin> skinSupplier) {
        this.skinSupplier = skinSupplier;
    }

    /** Skin milik akun yang sedang login. */
    public static Supplier<PlayerSkin> localPlayerSkin() {
        Minecraft mc = Minecraft.getInstance();
        var profile = mc.getGameProfile();
        AtomicReference<PlayerSkin> skin = new AtomicReference<>(DefaultPlayerSkin.get(profile));
        mc.getSkinManager().get(profile).thenAccept(r -> r.ifPresent(skin::set));
        return skin::get;
    }

    // =====================================================================
    //  Layout
    // =====================================================================

    public void setBounds(int x, int y, int w, int h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
    }

    /** Taruh panel di sisi kiri, otomatis beda untuk portrait / landscape. */
    public void placeOnLeft(int screenW, int screenH) {
        boolean portrait = screenH > screenW;
        int margin = Math.max(8, screenH / 40);
        int ph = (int) (screenH * (portrait ? 0.42f : 0.78f));
        int pw = (int) (ph * 0.70f); // cukup lebar supaya tidak terpotong saat berputar
        pw = Math.min(pw, (int) (screenW * (portrait ? 0.46f : 0.32f)));
        setBounds(margin, (screenH - ph) / 2, pw, ph);
    }

    public boolean isInside(double mx, double my) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // =====================================================================
    //  Opsi
    // =====================================================================

    public void setSensitivity(float degPerPixel) { this.sensitivity = degPerPixel; }
    public void setAllowPitch(boolean v) { this.allowPitch = v; }
    public void setFollowCursor(boolean v) { this.followCursor = v; }
    public void setFloorShadow(boolean v) { this.floorShadow = v; }
    public void setOuterLayers(boolean v) { this.outerLayers = v; }
    public void setAutoRotate(float degPerSec) { this.autoRotateDegPerSec = degPerSec; }

    /** Ganti latar panel. null = tanpa latar. Bisa diisi renderer Liquid Glass bawaan Nebula sendiri. */
    public void setBackdrop(Backdrop backdrop) { this.backdrop = backdrop; }

    /** Kontrak latar panel. focus = 0..1 (naik saat kursor di atas panel / sedang di-drag). */
    @FunctionalInterface
    public interface Backdrop {
        void draw(GuiGraphics ctx, int x, int y, int w, int h, double time, float focus);
    }

    /** Putar balik ke sudut awal lewat jalur terdekat (halus). */
    public void resetView() {
        yawTarget = DEFAULT_YAW + 360f * Math.round((yawTarget - DEFAULT_YAW) / 360f);
        yawVel = 0f;
        pitchTarget = DEFAULT_PITCH;
    }

    // =====================================================================
    //  Input (teruskan dari Screen / UI kamu)
    // =====================================================================

    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || !isInside(mx, my)) return false;
        long now = System.currentTimeMillis();
        if (now - lastClickMs < 300) {
            resetView();
            lastClickMs = 0;
            return true;
        }
        lastClickMs = now;
        dragging = true;
        yawVel = 0f;
        lastDragNanos = System.nanoTime();
        return true;
    }

    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!dragging || button != 0) return false;
        long now = System.nanoTime();
        float dtDrag = Math.max(0.004f, (now - lastDragNanos) / 1_000_000_000f);
        lastDragNanos = now;

        float dYaw = (float) dx * sensitivity;
        yawTarget += dYaw;
        float instVel = Mth.clamp(dYaw / dtDrag, -900f, 900f);
        yawVel = Mth.lerp(0.35f, yawVel, instVel);

        if (allowPitch) {
            pitchTarget = Mth.clamp(pitchTarget - (float) dy * sensitivity * 0.5f, -25f, 25f);
        }
        return true;
    }

    public boolean mouseReleased(double mx, double my, int button) {
        if (button != 0 || !dragging) return false;
        dragging = false;
        // kalau jari/kursor sempat berhenti sebelum dilepas, jangan kasih inertia
        if (System.nanoTime() - lastDragNanos > 80_000_000L) yawVel = 0f;
        return true;
    }

    // =====================================================================
    //  Render
    // =====================================================================

    public void render(GuiGraphics ctx, int mouseX, int mouseY) {
        long now = System.nanoTime();
        float dt = lastFrameNanos == 0
                ? 0.016f
                : Mth.clamp((now - lastFrameNanos) / 1_000_000_000f, 0.0005f, 0.05f);
        lastFrameNanos = now;

        ensureModels();
        update(dt, mouseX, mouseY);

        PlayerSkin skin = skinSupplier.get();
        Rig rig = skin.model() == PlayerModelType.SLIM ? slim : wide;
        Identifier texture = skin.body().texturePath();

        animate(rig, time);

        if (backdrop != null) backdrop.draw(ctx, x, y, w, h, time, focus);

        // area model: sedikit masuk dari tepi panel kalau ada backdrop
        int pad = backdrop != null ? Math.round(h * 0.05f) : 0;
        int mx = x + pad, my = y + pad, mw = w - 2 * pad, mh = h - 2 * pad;

        if (floorShadow) drawFloorShadow(ctx, mx, my, mw, mh);

        // goyang idle kecil pada yaw supaya tidak "beku" saat didiamkan
        float wobble = 1.6f * sin(time * 0.40) * calm;
        float intro = -80f * (1f - easeOutCubic(introT));
        float yaw = yawShown + wobble + intro;
        float pitch = pitchShown + 0.8f * sin(time * 0.33 + 1.0) * calm;

        float scale = mh * MODEL_FIT;
        ctx.submitSkinRenderState(rig.model, texture, scale, pitch, yaw, Y_PIVOT, mx, my, mx + mw, my + mh);
    }

    // =====================================================================
    //  Update state (rotasi, inertia, look-at)
    // =====================================================================

    private void update(float dt, int mouseX, int mouseY) {
        time += dt;
        introT = Math.min(1f, introT + dt / INTRO_SECONDS);

        if (!dragging) {
            yawTarget += (yawVel + autoRotateDegPerSec) * dt;
            yawVel *= (float) Math.exp(-dt * 3.2f);          // inertia meluruh
            if (Math.abs(yawVel) < 0.4f) yawVel = 0f;
            pitchTarget += (DEFAULT_PITCH - pitchTarget) * (1f - (float) Math.exp(-dt * 4f));
        }

        // pengikut sudut (exponential smoothing, tidak bergantung FPS)
        float k = 1f - (float) Math.exp(-dt * 20f);
        yawShown += (yawTarget - yawShown) * k;
        pitchShown += (pitchTarget - pitchShown) * k;

        // jaga angka tetap kecil
        if (yawTarget > 540f)  { yawTarget -= 360f; yawShown -= 360f; }
        if (yawTarget < -540f) { yawTarget += 360f; yawShown += 360f; }

        float calmTarget = (dragging || Math.abs(yawVel) > 5f) ? 0f : 1f;
        calm += (calmTarget - calm) * (1f - (float) Math.exp(-dt * 3f));

        float focusTarget = dragging ? 1f : (isInside(mouseX, mouseY) ? 0.55f : 0f);
        focus += (focusTarget - focus) * (1f - (float) Math.exp(-dt * 8f));

        // kepala melirik kursor, hanya saat karakter menghadap ke layar
        float tYaw = 0f, tPitch = 0f;
        if (followCursor) {
            float cx = x + w / 2f;
            float cy = y + h * 0.20f;
            float nx = Mth.clamp((mouseX - cx) / (h * 0.9f), -1f, 1f);
            float ny = Mth.clamp((mouseY - cy) / (h * 0.9f), -1f, 1f);
            float facing = (float) Math.max(0.0, Math.cos(Math.toRadians(yawShown - FRONT_YAW)));
            float weight = facing * facing;
            tYaw = nx * 0.55f * weight;
            tPitch = ny * 0.30f * weight;
        }
        float lk = 1f - (float) Math.exp(-dt * 6f);
        lookYaw += (tYaw - lookYaw) * lk;
        lookPitch += (tPitch - lookPitch) * lk;
    }

    // =====================================================================
    //  Animasi idle
    //  Semua gerak = jumlah beberapa sinus dengan frekuensi berbeda-beda,
    //  jadi tidak terasa berulang / mekanis.
    // =====================================================================

    private void animate(Rig r, double t) {
        for (ModelPart p : r.all) p.resetPose();

        float breath = sin(t * TAU / 4.6);           // -1..1, napas ~4.6 detik
        float breathUp = 0.5f + 0.5f * breath;       // 0..1
        float sway = 0.018f * sin(t * 0.55) + 0.008f * sin(t * 1.31 + 0.7); // goyang torso (rad)
        float lean = 0.012f + 0.010f * breath;       // condong depan tipis
        float shift = sin(t * 0.50);                 // geser berat badan

        // kaki
        r.rLeg.xRot =  0.020f * shift;
        r.lLeg.xRot = -0.020f * shift;
        r.rLeg.zRot  =  0.008f + 0.005f * shift;
        r.lLeg.zRot  = -0.008f + 0.005f * shift;

        // badan
        r.body.xRot = lean;

        // lengan: ayun pelan + bahu naik saat tarik napas
        float armRoll = 0.06f + 0.035f * breathUp;
        r.rArm.xRot = lean + 0.045f * sin(t * 1.05) + 0.018f * sin(t * 2.30 + 1.0);
        r.lArm.xRot = lean + 0.045f * sin(t * 1.05 + 2.6) + 0.018f * sin(t * 2.10 + 0.4);
        r.rArm.zRot  =  armRoll + 0.020f * sin(t * 0.60);
        r.lArm.zRot  = -armRoll - 0.020f * sin(t * 0.60 + 1.2);
        r.rArm.y -= 0.22f * breathUp;
        r.lArm.y -= 0.22f * breathUp;

        // kepala: menoleh pelan + ikut kursor (tanda minus: kursor di kanan layar => kepala ke kiri karakter)
        r.head.yRot   = 0.20f * sin(t * 0.42) + 0.07f * sin(t * 1.07 + 2.1) - lookYaw;
        r.head.xRot = -lean * 0.8f + 0.035f * sin(t * 0.61 + 0.9) - 0.012f * breath + lookPitch;
        r.head.zRot  = 0.025f * sin(t * 0.37 + 0.4);

        // torso (badan + lengan + kepala) bergoyang bersama, berporos di pinggul (y = 12)
        rotateAbout(r.body, 0f, 12f, sway);
        rotateAbout(r.head, 0f, 12f, sway);
        rotateAbout(r.rArm, 0f, 12f, sway);
        rotateAbout(r.lArm, 0f, 12f, sway);

        r.hat.visible = outerLayers;
        r.jacket.visible = outerLayers;
        r.rSleeve.visible = outerLayers;
        r.lSleeve.visible = outerLayers;
        r.rPants.visible = outerLayers;
        r.lPants.visible = outerLayers;
    }

    /** Putar sebuah part mengelilingi titik (px, py) pada bidang XY model, sekaligus tambah roll-nya. */
    private static void rotateAbout(ModelPart part, float px, float py, float theta) {
        float dx = part.x - px;
        float dy = part.y - py;
        float c = (float) Math.cos(theta);
        float s = (float) Math.sin(theta);
        part.x = px + dx * c - dy * s;
        part.y = py + dx * s + dy * c;
        part.zRot += theta;
    }

    // =====================================================================
    //  Bayangan lantai (elips lembut dari beberapa lapis transparan)
    // =====================================================================

    private void drawFloorShadow(GuiGraphics ctx, int px, int py, int pw, int ph) {
        int cx = px + pw / 2;
        int feetY = Math.round(py + ph * 0.5f + ph * FEET_OFFSET);
        int rx = Math.round(pw * 0.30f);
        int ry = Math.max(3, Math.round(ph * 0.022f));
        final int layers = 6;
        final int color = 0x1A000000; // hitam, alpha ~10% per lapis

        for (int layer = 0; layer < layers; layer++) {
            float k = 1f - layer / (float) layers;
            int lrx = Math.max(1, Math.round(rx * k));
            int lry = Math.max(1, Math.round(ry * k));
            for (int dy = -lry; dy <= lry; dy++) {
                float f = dy / (float) lry;
                int half = Math.round(lrx * (float) Math.sqrt(Math.max(0f, 1f - f * f)));
                ctx.fill(cx - half, feetY + dy, cx + half, feetY + dy + 1, color);
            }
        }
    }

    // =====================================================================
    //  Model
    // =====================================================================

    private void ensureModels() {
        EntityModelSet models = Minecraft.getInstance().getEntityModels();
        if (wide != null && models == bakedFrom) return; // rebuild otomatis setelah resource reload (F3+T)
        bakedFrom = models;
        wide = new Rig(new PlayerModel(models.bakeLayer(ModelLayers.PLAYER), false));
        slim = new Rig(new PlayerModel(models.bakeLayer(ModelLayers.PLAYER_SLIM), true));
    }

    /** Kumpulan part yang dianimasikan (diambil lewat nama, supaya tidak tergantung visibilitas field). */
    private static final class Rig {
        final PlayerModel model;
        final ModelPart head, hat, body, jacket;
        final ModelPart rArm, lArm, rSleeve, lSleeve;
        final ModelPart rLeg, lLeg, rPants, lPants;
        final List<ModelPart> all;

        Rig(PlayerModel model) {
            this.model = model;
            head    = model.head;
            hat     = model.hat;
            body    = model.body;
            jacket  = model.jacket;
            rArm    = model.rightArm;
            lArm    = model.leftArm;
            rSleeve = model.rightSleeve;
            lSleeve = model.leftSleeve;
            rLeg    = model.rightLeg;
            lLeg    = model.leftLeg;
            rPants  = model.rightPants;
            lPants  = model.leftPants;
            all = List.of(head, hat, body, jacket, rArm, lArm, rSleeve, lSleeve, rLeg, lLeg, rPants, lPants);
        }
    }

    // =====================================================================
    //  Util
    // =====================================================================

    private static float sin(double v) {
        return (float) Math.sin(v);
    }

    private static float easeOutCubic(float t) {
        float inv = 1f - t;
        return 1f - inv * inv * inv;
    }
}
